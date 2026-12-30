package shop.terramoor.github.io.settings

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.CouiHapticEffect
import io.github.suqi8.coui.kmp.utils.rememberCouiHaptic
import shop.terramoor.github.io.R

@Composable
internal fun UnsupportedSettingsPage(
    @StringRes title: Int,
    @StringRes summary: Int,
    onLongPressAcknowledge: (() -> Unit)? = null,
) {
    val haptic = rememberCouiHaptic()
    val acknowledgeLabel = stringResource(R.string.astraflow_acknowledge)
    BackHandler { }
    Scaffold(modifier = Modifier.fillMaxSize(), containerColor = COUITheme.colorScheme.background) {
        OverlayDialog(
            show = true,
            title = stringResource(title),
            titleColor = COUITheme.colorScheme.error,
            summary = stringResource(summary),
            onDismissRequest = {},
        ) {
            if (onLongPressAcknowledge != null) {
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).semantics {
                        onLongClick(label = acknowledgeLabel) {
                            haptic(CouiHapticEffect.ShortTripleVibrate)
                            onLongPressAcknowledge()
                            true
                        }
                    },
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text(acknowledgeLabel, style = COUITheme.textStyles.buttonL)
                }
            }
        }
    }
}

@Composable
internal fun SettingsDialog(
    onDismissRequest: () -> Unit,
    title: String,
    confirmAction: DialogButtonBarAction,
    message: String? = null,
    dismissAction: DialogButtonBarAction? = null,
    destructive: Boolean = false,
    content: @Composable () -> Unit = {},
) {
    val blur = panelBlur(MaterialBlurDefaults::dialog)
    OverlayDialog(
        show = true,
        title = title,
        summary = message,
        backgroundModifier = blur?.backgroundModifier ?: Modifier,
        backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
        materialStroke = blur != null,
        onDismissRequest = onDismissRequest,
    ) {
        content()
        DialogButtonBar(
            negative = dismissAction,
            positive = confirmAction.takeUnless { destructive },
            neutral = confirmAction.takeIf { destructive },
        )
    }
}
