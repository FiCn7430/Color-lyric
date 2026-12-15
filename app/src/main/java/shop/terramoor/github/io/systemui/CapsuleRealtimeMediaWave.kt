package shop.terramoor.github.io.systemui

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.audiofx.Visualizer
import android.os.Handler
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import android.view.Choreographer
import shop.terramoor.github.io.diagnostics.DiagnosticLog
import kotlin.math.ceil
import kotlin.math.sqrt

/** Captures only the selected player's permitted audio session; every failure leaves OEM bars intact. */
internal class CapsuleRealtimeMediaWave(
    context: android.content.Context,
    private val main: Handler,
    private val onLevels: (FloatArray?) -> Unit,
    private val diagnostics: DiagnosticLog,
) : AutoCloseable {
    // An OEM plugin context can return null for applicationContext.
    private val appContext = context.applicationContext ?: context
    private val audio = appContext.getSystemService(AudioManager::class.java)
    private val power = appContext.getSystemService(PowerManager::class.java)
    private val keyguard = appContext.getSystemService(KeyguardManager::class.java)
    private val uidCache = HashMap<String, Int>()
    private val playerState by lazy { AudioPlaybackConfiguration::class.java.getMethod("getPlayerState") }
    private val clientUid by lazy { AudioPlaybackConfiguration::class.java.getMethod("getClientUid") }
    private val sessionId by lazy { AudioPlaybackConfiguration::class.java.getMethod("getSessionId") }
    private val deviceIds = runCatching {
        AudioPlaybackConfiguration::class.java.getDeclaredField("mDeviceIds").apply { isAccessible = true }
    }.getOrNull()
    private var packageName: String? = null
    private var enabled = false
    private var playing = false
    private var visible = false
    private var lastInteractive: Boolean? = null
    private var registered = false
    private var screenReceiverRegistered = false
    private var visualizer: Visualizer? = null
    private var openingVisualizer: Visualizer? = null
    private var visualizerSession = -1
    private var captureSize = 0
    private var generation = 0
    private var lastFrameAt = 0L
    private val lastDrawn = FloatArray(BAR_COUNT)
    private var targetLevels = FloatArray(BAR_COUNT)
    private var previousAnimationFrame = 0L
    private var animationPosted = false
    private var pendingDelivery: Runnable? = null
    private var reportedCaptureFrame = false

    private val animationFrame = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            animationPosted = false
            if (visualizer == null) return
            val elapsedMs = ((frameTimeNanos - previousAnimationFrame) / 1_000_000f).coerceIn(0f, 50f)
            previousAnimationFrame = frameTimeNanos
            var moving = false
            for (index in lastDrawn.indices) {
                val current = lastDrawn[index]
                val target = targetLevels[index]
                val duration = if (target > current) ATTACK_MS else RELEASE_MS
                val next = target + (current - target) * kotlin.math.exp(-elapsedMs / duration)
                if (kotlin.math.abs(target - next) < 0.003f) {
                    lastDrawn[index] = target
                } else {
                    lastDrawn[index] = next
                    moving = true
                }
            }
            onLevels(lastDrawn.copyOf())
            if (moving) {
                animationPosted = true
                Choreographer.getInstance().postFrameCallback(this)
            }
        }
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) stopCapture(null) else reconcile()
        }
    }

    private val playbackCallback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configurations: MutableList<AudioPlaybackConfiguration>?) {
            reconcile()
        }
    }

    private val watchdog = object : Runnable {
        override fun run() {
            if (visualizer == null) return
            if (SystemClock.elapsedRealtime() - lastFrameAt > FRAME_TIMEOUT_MS) {
                stopCapture("音频采样中断，已恢复系统律动")
            } else {
                main.postDelayed(this, WATCHDOG_INTERVAL_MS)
            }
        }
    }

    fun update(packageName: String?, enabled: Boolean, playing: Boolean, visible: Boolean) {
        val nextPackage = packageName?.takeIf(String::isNotBlank)
        val interactive = power?.isInteractive == true && keyguard?.isKeyguardLocked != true
        val changed = this.packageName != nextPackage || this.enabled != enabled || this.playing != playing ||
            this.visible != visible || lastInteractive != interactive
        if (!changed) return
        if (this.packageName != nextPackage) stopCapture(null)
        this.packageName = nextPackage
        this.enabled = enabled
        this.playing = playing
        this.visible = visible
        lastInteractive = interactive
        reconcile()
    }

    private fun reconcile() {
        if (audio == null || !enabled) {
            stopCapture(null)
            if (registered) runCatching { audio?.unregisterAudioPlaybackCallback(playbackCallback) }
            registered = false
            if (screenReceiverRegistered) runCatching { appContext.unregisterReceiver(screenReceiver) }
            screenReceiverRegistered = false
            return
        }
        if (!registered) {
            try {
                audio.registerAudioPlaybackCallback(playbackCallback, main)
                registered = true
            } catch (failure: RuntimeException) {
                diagnostics.failure("Register media waveform playback observer", failure)
                return
            }
        }
        if (!screenReceiverRegistered) {
            try {
                appContext.registerReceiver(screenReceiver, IntentFilter().apply {
                    addAction(Intent.ACTION_SCREEN_OFF)
                    addAction(Intent.ACTION_SCREEN_ON)
                    addAction(Intent.ACTION_USER_PRESENT)
                }, Context.RECEIVER_NOT_EXPORTED)
                screenReceiverRegistered = true
            } catch (failure: RuntimeException) {
                diagnostics.failure("Register media waveform screen observer", failure)
            }
        }
        if (!playing || !visible || power?.isInteractive != true || keyguard?.isKeyguardLocked == true) {
            stopCapture(null)
            return
        }
        val owner = packageName ?: run { stopCapture(null); return }
        val uid = runCatching { uidCache.getOrPut(owner) {
            appContext.packageManager.getApplicationInfo(owner, 0).uid
        } }.getOrElse {
            diagnostics.failure("Resolve media waveform player", it)
            stopCapture(null)
            return
        }
        val configs = runCatching { audio.activePlaybackConfigurations }.getOrElse {
            diagnostics.failure("Read media waveform playback sessions", it)
            stopCapture("无法读取播放器音频，已恢复系统律动")
            return
        }
        val matches = configs.filter { config ->
            runCatching {
                playerState.invoke(config) == PLAYER_STATE_STARTED && clientUid.invoke(config) == uid &&
                    config.audioAttributes.usage == AudioAttributes.USAGE_MEDIA &&
                    config.audioAttributes.allowedCapturePolicy != AudioAttributes.ALLOW_CAPTURE_BY_NONE
            }.getOrDefault(false)
        }
        val selected = matches.singleOrNull()
        if (selected == null) {
            stopCapture(null)
            return
        }
        val id = runCatching { (sessionId.invoke(selected) as Number).toInt() }.getOrDefault(0)
        if (id <= 0) {
            stopCapture(null)
            return
        }
        if (visualizerSession != id || visualizer == null) startCapture(id, selected)
    }

    private fun startCapture(id: Int, config: AudioPlaybackConfiguration) {
        stopCapture(null)
        val ticket = ++generation
        try {
            val created = Visualizer(id)
            openingVisualizer = created
            val range = Visualizer.getCaptureSizeRange()
            check(range[0] <= DESIRED_CAPTURE_SIZE && range[1] >= DESIRED_CAPTURE_SIZE) {
                "Required FFT capture size is unavailable"
            }
            val size = largestPowerOfTwoAtMost(DESIRED_CAPTURE_SIZE)
            check(created.setCaptureSize(size) == Visualizer.SUCCESS) { "Unsupported FFT capture size" }
            val captureRate = minOf(CAPTURE_RATE_MILLIHZ, Visualizer.getMaxCaptureRate())
            val delay = outputDelay(config)
            check(created.setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                override fun onWaveFormDataCapture(visualizer: Visualizer?, waveform: ByteArray?, samplingRate: Int) = Unit

                override fun onFftDataCapture(source: Visualizer?, fft: ByteArray?, samplingRate: Int) {
                    val captured = fft?.copyOf() ?: return
                    main.post {
                        if (ticket != generation || this@CapsuleRealtimeMediaWave.visualizer !== source) return@post
                        val levels = calculate(captured, samplingRate)
                        if (delay == 0) publish(levels) else {
                            pendingDelivery?.let(main::removeCallbacks)
                            val delivery = Runnable {
                                if (ticket == generation && this@CapsuleRealtimeMediaWave.visualizer === source) publish(levels)
                            }
                            pendingDelivery = delivery
                            main.postDelayed(delivery, delay.toLong())
                        }
                    }
                }
            }, captureRate, false, true) == Visualizer.SUCCESS) { "Visualizer listener could not start" }
            check(created.setEnabled(true) == Visualizer.SUCCESS) { "Visualizer could not start" }
            visualizer = created
            openingVisualizer = null
            captureSize = size
            visualizerSession = id
            lastFrameAt = SystemClock.elapsedRealtime()
            reportedCaptureFrame = false
            main.removeCallbacks(watchdog)
            main.postDelayed(watchdog, WATCHDOG_INTERVAL_MS)
        } catch (failure: RuntimeException) {
            diagnostics.failure("Start media waveform capture", failure)
            runCatching { openingVisualizer?.release() }
            openingVisualizer = null
            stopCapture("播放器不允许音频采样，已恢复系统律动")
        }
    }

    private fun publish(raw: FloatArray) {
        if (!reportedCaptureFrame && raw.any { it > 0f }) {
            reportedCaptureFrame = true
            Log.i(TAG, "Realtime media waveform received a nonzero FFT frame")
        }
        lastFrameAt = SystemClock.elapsedRealtime()
        pendingDelivery = null
        targetLevels = raw
        if (!animationPosted) {
            previousAnimationFrame = System.nanoTime()
            animationPosted = true
            Choreographer.getInstance().postFrameCallback(animationFrame)
        }
    }

    private fun calculate(fft: ByteArray, samplingRateMilliHz: Int): FloatArray {
        if (captureSize <= 0 || fft.size != captureSize || samplingRateMilliHz <= 0) return FloatArray(BAR_COUNT)
        val nyquist = samplingRateMilliHz / 2000.0
        val boundaries = IntArray(BAND_EDGES.size) { edge ->
            ceil(BAND_EDGES[edge] / (nyquist / (captureSize / 2.0))).toInt()
                .coerceIn(1, captureSize / 2)
        }
        return FloatArray(BAR_COUNT) { band ->
            var power = 0.0
            for (bin in boundaries[band] until boundaries[band + 1]) {
                val real = fft[bin * 2].toInt()
                val imaginary = fft[bin * 2 + 1].toInt()
                val binPower = real * real + imaginary * imaginary
                if (binPower > 2) power += binPower
            }
            val amplitude = sqrt(power) / 128.0
            val energy = ((amplitude - 0.015).coerceAtLeast(0.0) / 0.985).coerceIn(0.0, 1.0)
            (energy / (0.4 + 0.6 * energy)).toFloat()
        }
    }

    private fun outputDelay(config: AudioPlaybackConfiguration): Int {
        val ids = runCatching { deviceIds?.get(config) as? IntArray }.getOrNull() ?: return 0
        val outputs = runCatching { audio?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty() }.getOrDefault(emptyArray())
        return if (ids.any { id -> outputs.any { it.id == id && it.type in BLUETOOTH_OUTPUTS } }) BLUETOOTH_DELAY_MS else 0
    }

    private fun stopCapture(message: String?) {
        generation++
        pendingDelivery?.let(main::removeCallbacks)
        pendingDelivery = null
        main.removeCallbacks(watchdog)
        val previous = visualizer
        visualizer = null
        openingVisualizer = null
        visualizerSession = -1
        captureSize = 0
        if (animationPosted) Choreographer.getInstance().removeFrameCallback(animationFrame)
        animationPosted = false
        lastDrawn.fill(0f)
        if (previous != null) {
            runCatching { previous.enabled = false }
            runCatching { previous.release() }
        }
        onLevels(null)
        if (message != null) diagnostics.note(message)
    }

    override fun close() {
        enabled = false
        stopCapture(null)
        if (registered) runCatching { audio?.unregisterAudioPlaybackCallback(playbackCallback) }
        registered = false
        if (screenReceiverRegistered) runCatching { appContext.unregisterReceiver(screenReceiver) }
        screenReceiverRegistered = false
    }

    private fun largestPowerOfTwoAtMost(value: Int): Int = Integer.highestOneBit(value.coerceAtLeast(1))

    private companion object {
        const val PLAYER_STATE_STARTED = 2
        const val DESIRED_CAPTURE_SIZE = 1024
        const val CAPTURE_RATE_MILLIHZ = 12_500
        const val ATTACK_MS = 45f
        const val RELEASE_MS = 105f
        const val BLUETOOTH_DELAY_MS = 60
        const val WATCHDOG_INTERVAL_MS = 250L
        const val FRAME_TIMEOUT_MS = 750L
        const val BAR_COUNT = 6
        val BAND_EDGES = intArrayOf(40, 125, 315, 800, 2_000, 5_000, 16_000)
        val BLUETOOTH_OUTPUTS = setOf(
            android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            android.media.AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            android.media.AudioDeviceInfo.TYPE_BLE_HEADSET,
        )
    }
}
