# 日本語

ColorOS 16 / 17 の純正フルイドクラウドに歌詞を表示する LSPosed モジュールです。文字単位のハイライト、2行表示、ジャケットに合わせた色調整、表示スタイルのリアルタイム変更に対応しています。

## プレビュー

| 2行表示 + 翻訳 | 1行表示 |
| --- | --- |
| ![2行表示 + 翻訳](https://raw.githubusercontent.com/Luckyumimi/Color-lyric/main/docs/previews/capsule-preview.webp) | ![1行表示](https://raw.githubusercontent.com/Luckyumimi/Color-lyric/main/docs/previews/capsule-preview-single-line.webp) |

| 2行の原文（現在の行 + 次の行） | 色調整オフ（2行翻訳） |
| --- | --- |
| ![2行の原文（現在の行 + 次の行）](https://raw.githubusercontent.com/Luckyumimi/Color-lyric/main/docs/previews/capsule-preview-two-line-lyrics.webp) | ![色調整オフ（2行翻訳）](https://raw.githubusercontent.com/Luckyumimi/Color-lyric/main/docs/previews/capsule-preview-tint-off.webp) |

## インストール

1. [Releases](https://github.com/Luckyumimi/Color-lyric/releases) から APK をダウンロードしてインストールします。
2. LSPosed で Color lyric を有効にし、「システム UI」と「システムフレームワーク」にチェックを入れてから、端末を再起動します。
3. 「ホーム」でフルイドクラウドの歌詞を有効にし、「歌詞」で取得方法を選び、「調整」で表示スタイルを設定します。HDR ハイライトは文字設定から有効にできます。画面に HDR 輝度の余裕がある場合、現在の歌詞を明るく表示します。

「歌詞」では、内蔵オンライン検索、LyricInfo、词幕、SuperLyric に対応しています。手動検索、キャッシュ管理、AI 翻訳の設定もできます。各取得方法の有効条件は[歌詞取得方法の比較](docs/歌词获取方式比较.md)をご覧ください。

词幕モジュールは Color lyric 経由で歌詞を取得できます。

本モジュールはネットワーク経由で歌詞を取得します。词幕で歌詞を取得する場合、Color lyric 自身も LyricInfo の歌詞プロバイダーとして動作し、LyricInfo フィールドを読み取る他のモジュールに歌詞を提供できます。

## モジュール構成

主なソースコードは `app/src/main/java/shop/terramoor/github/io/` にあります。

| ディレクトリ | 役割 |
| --- | --- |
| `settings/` | COUI 設定画面、歌詞ソース、キャッシュ、バックアップ |
| `lyrics/` | メディアセッションの読み取り、歌詞解析、タイムライン制御 |
| `systemui/` | フルイドクラウドへの Hook、歌詞と背景の描画、無効化時の純正 UI 復元 |
| `app/src/main/java/io/github/libxposed/service/` | LSPosed API 102 設定サービスの呼び出し元を検証 |
| `app/src/main/resources/META-INF/xposed/` | モジュールのエントリーポイントとシステムフレームワーク、システム UI の対象範囲を定義 |
| `third_party/` | 内蔵の汎用歌詞取得機能と词幕プラグインホスト |
| `app/src/test/`、`app/src/androidTest/` | JVM 単体テストと端末テスト |

## 開発とフィードバック

Android SDK 37 と JDK 25 を使用します。`./gradlew :app:assembleLocalDebug :app:testLocalDebugUnitTest` でビルドとテストを実行できます。Windows では `gradlew.bat` を使用してください。詳しくは[リリースガイド](docs/lsposed/submission.md)と[受け入れ記録](docs/acceptance.md)をご覧ください。

問題が発生した場合は、「About」から診断ログをエクスポートし、端末モデル、OS とプレーヤーのバージョン、再現手順、LSPosed ログを添えて [Issues](https://github.com/Luckyumimi/Color-lyric/issues) に報告してください。QQ グループ：`1102727864`。

## Star

<a href="https://www.star-history.com/#Luckyumimi/Color-lyric&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=Luckyumimi/Color-lyric&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=Luckyumimi/Color-lyric&type=Date" />
    <img alt="Star の推移" src="https://api.star-history.com/svg?repos=Luckyumimi/Color-lyric&type=Date" />
  </picture>
</a>

## 👀 アクセス数

![アクセス数](https://count.getloli.com/get/@Luckyumimi_Color-lyric?theme=3d-num)

## 謝辞

- 関連プロジェクト：[COUI for Compose](https://github.com/suqi8/coui)、[ColorOS Live Lyrics Providers](https://github.com/Andrea-lyz/ColorOS-Live-Lyrics-Providers)、[LyricProvider](https://github.com/tomakino/LyricProvider)、[HyperLyrics Enhanced](https://github.com/juren233/HyperLyrics-Enhanced)、[HLE Providers](https://github.com/juren233/HLE-Providers)、[Lyricon](https://github.com/tomakino/lyricon)、[SuperLyric](https://github.com/HChenX/SuperLyric)、[SuperLyricApi](https://github.com/HChenX/SuperLyricApi)、[Apple Music-like Lyrics (AMLL)](https://github.com/amll-dev/applemusic-like-lyrics)。
- オンライン歌詞：[Apple Music](https://music.apple.com/)、[QQ Music](https://y.qq.com/)、[NetEase Cloud Music](https://music.163.com/)、[Kugou Music](https://www.kugou.com/)、[Better Lyrics](https://betterlyrics.org/)、[Unison](https://unison.betterlyrics.org/)、[Paxsenix](https://lyrics.paxsenix.org/)、[LRCLIB](https://lrclib.net/)、[LyricsPlus](https://lyricsplus.binimum.org/)、[lrc.red](https://lrc.red/)、[Karalyr](https://www.karalyr.com/)、[AMLL TTML DB](https://github.com/amll-dev/amll-ttml-db)、[LunaBeat / TTML Hub](https://2755337087.github.io/ttml-hub/)。
- オープンソース依存関係：[libxposed API](https://github.com/libxposed/api)、[libxposed Service](https://github.com/libxposed/service)、[DexKit](https://github.com/LuckyPray/DexKit)、[KavaRef](https://github.com/HighCapable/KavaRef)、[AndroidX / Jetpack Compose](https://github.com/androidx/androidx)、[kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)、[OkHttp](https://github.com/lysine-dev/okhttp)、[Brotli](https://github.com/google/brotli)。

## ライセンス

[Apache License 2.0](LICENSE)。サードパーティのライセンスについては、[汎用歌詞取得機能の NOTICE](third_party/coloros-lyrics-providers/NOTICE) と [HLE プラグインホストの説明](third_party/hle-provider-host/README.md)をご覧ください。
