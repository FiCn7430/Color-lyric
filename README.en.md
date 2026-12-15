# English

An LSPosed module that displays lyrics in the native ColorOS 16 / 17 Fluid Cloud. It supports per-word highlighting, two lyric rows, cover-based coloring, and live style adjustments.

## Preview

| Two rows + translation | Single row |
| --- | --- |
| ![Two rows + translation](https://raw.githubusercontent.com/Luckyumimi/Color-lyric/main/docs/previews/capsule-preview.webp) | ![Single row](https://raw.githubusercontent.com/Luckyumimi/Color-lyric/main/docs/previews/capsule-preview-single-line.webp) |

| Two original lyric rows (current + next) | Two translated rows with coloring off |
| --- | --- |
| ![Two original lyric rows (current + next)](https://raw.githubusercontent.com/Luckyumimi/Color-lyric/main/docs/previews/capsule-preview-two-line-lyrics.webp) | ![Two translated rows with coloring off](https://raw.githubusercontent.com/Luckyumimi/Color-lyric/main/docs/previews/capsule-preview-tint-off.webp) |

## Installation

1. Download and install the APK from [Releases](https://github.com/Luckyumimi/Color-lyric/releases).
2. Enable Color lyric in LSPosed, select “System UI” and “System Framework,” then reboot your phone.
3. Turn on Fluid Cloud lyrics on the Home tab, choose a source on Lyrics, and configure the appearance on Tuning. HDR highlighting can be enabled in the text settings; it brightens the current lyric when the display has HDR headroom.

The Lyrics tab supports built-in online lookup, LyricInfo, 词幕, and SuperLyric. It also provides manual search, cache management, and AI translation settings. See [Lyrics source comparison](docs/歌词获取方式比较.md) for each source’s requirements.

The 词幕 module can now retrieve lyrics through Color lyric.

Color lyric retrieves lyrics over the network. When lyrics are fetched through 词幕, Color lyric can also act as a LyricInfo lyric provider and serve lyrics to other modules that read LyricInfo fields.

## Project structure

The main source code is under `app/src/main/java/shop/terramoor/github/io/`.

| Directory | Responsibility |
| --- | --- |
| `settings/` | COUI settings UI, lyric sources, cache, and backups |
| `lyrics/` | Reads media sessions, parses lyrics, and schedules the timeline |
| `systemui/` | Hooks Fluid Cloud, draws lyrics and backgrounds, and restores the native UI when disabled |
| `app/src/main/java/io/github/libxposed/service/` | Verifies callers of the LSPosed API 102 settings service |
| `app/src/main/resources/META-INF/xposed/` | Declares module entry points and System Framework / System UI scopes |
| `third_party/` | Bundled general-purpose lyric retrieval and the 词幕 plugin host |
| `app/src/test/`, `app/src/androidTest/` | JVM unit tests and device tests |

## Development and feedback

Use Android SDK 37 and JDK 25. Build and run unit tests with `./gradlew :app:assembleLocalDebug :app:testLocalDebugUnitTest`; on Windows, use `gradlew.bat`. See the [release guide](docs/lsposed/submission.md) and [acceptance record](docs/acceptance.md) for details.

To report an issue, export diagnostics from About and include your device model, OS and player versions, reproduction steps, and LSPosed logs in [Issues](https://github.com/Luckyumimi/Color-lyric/issues). QQ group: `1102727864`.

## Star

<a href="https://www.star-history.com/#Luckyumimi/Color-lyric&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=Luckyumimi/Color-lyric&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=Luckyumimi/Color-lyric&type=Date" />
    <img alt="Star history" src="https://api.star-history.com/svg?repos=Luckyumimi/Color-lyric&type=Date" />
  </picture>
</a>

## 👀 Visits

![Visit counter](https://count.getloli.com/get/@Luckyumimi_Color-lyric?theme=3d-num)

## Acknowledgements

- Related projects: [COUI for Compose](https://github.com/suqi8/coui), [ColorOS Live Lyrics Providers](https://github.com/Andrea-lyz/ColorOS-Live-Lyrics-Providers), [LyricProvider](https://github.com/tomakino/LyricProvider), [HyperLyrics Enhanced](https://github.com/juren233/HyperLyrics-Enhanced), [HLE Providers](https://github.com/juren233/HLE-Providers), [Lyricon](https://github.com/tomakino/lyricon), [SuperLyric](https://github.com/HChenX/SuperLyric), [SuperLyricApi](https://github.com/HChenX/SuperLyricApi), and [Apple Music-like Lyrics (AMLL)](https://github.com/amll-dev/applemusic-like-lyrics).
- Online lyrics: [Apple Music](https://music.apple.com/), [QQ Music](https://y.qq.com/), [NetEase Cloud Music](https://music.163.com/), [Kugou Music](https://www.kugou.com/), [Better Lyrics](https://betterlyrics.org/), [Unison](https://unison.betterlyrics.org/), [Paxsenix](https://lyrics.paxsenix.org/), [LRCLIB](https://lrclib.net/), [LyricsPlus](https://lyricsplus.binimum.org/), [lrc.red](https://lrc.red/), [Karalyr](https://www.karalyr.com/), [AMLL TTML DB](https://github.com/amll-dev/amll-ttml-db), and [LunaBeat / TTML Hub](https://2755337087.github.io/ttml-hub/).
- Open-source dependencies: [libxposed API](https://github.com/libxposed/api), [libxposed Service](https://github.com/libxposed/service), [DexKit](https://github.com/LuckyPray/DexKit), [KavaRef](https://github.com/HighCapable/KavaRef), [AndroidX / Jetpack Compose](https://github.com/androidx/androidx), [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization), [OkHttp](https://github.com/lysine-dev/okhttp), and [Brotli](https://github.com/google/brotli).

## License

[Apache License 2.0](LICENSE). For third-party licenses, see the [general lyric retrieval NOTICE](third_party/coloros-lyrics-providers/NOTICE) and the [HLE plugin host notes](third_party/hle-provider-host/README.md).
