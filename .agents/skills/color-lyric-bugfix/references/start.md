# 启动与环境

## 将任务交给本地 Agent

- 在 WorkBuddy 等工具中打开可访问本地终端和文件的工作区。终端在云端时，源码分析和构建可在能力允许时继续，手机连接步骤通过用户自己的电脑完成。
- Agent 先查看当前目录并核对 `git rev-parse --show-toplevel` 和 `git remote -v`。找到已有的 Color lyric 仓库就直接使用。若用户工作区内有同名但来源不同的目录，选独立的新目录，并在进入后核对远端。
- 用户能提供旧 APK 或 release 版本时，先记下版本名、版本号和包名，区分报告发生在用户安装的版本还是当前工作树。版本相差较大时，对照对应 tag 的实现，保留本地修改。

下面是有本机 Git 和工作区读写权限时的命令。仅在目标目录可新建或为空时克隆。先选择一条克隆命令，成功后再进入目录。使用代理的用户按自己的实际地址替换示例，已有本机 mihomo 时可用 `127.0.0.1:7890`。

```powershell
git clone https://github.com/Luckyumimi/Color-lyric.git Color-lyric
```

```powershell
git -c http.proxy=http://127.0.0.1:7890 -c https.proxy=http://127.0.0.1:7890 clone https://github.com/Luckyumimi/Color-lyric.git Color-lyric
```

```powershell
Set-Location -LiteralPath Color-lyric
git status --short --branch
Get-Content -LiteralPath '.agents/skills/color-lyric-bugfix/SKILL.md' -Encoding UTF8
```

- 如果克隆后的分支没有技能文件，查看用户指定的分支、已获得的本地仓库或单独提供的技能目录，读取实际存在的文件。技能尚未推送时，用户可在工具里打开包含该技能的本地工作区。
- 找不到 `git` 时，先查本地已安装的 Git 或 IDE。确实缺少时，一次只指导安装 Git 并重新打开终端。用户明确需要离线作业时，使用手头的源码目录或源码 ZIP，记录其可核对的版本信息。
- 文件读取、Git、Gradle、ADB 需要在各自可用的环境运行。出现权限提示时讲清楚用途，让用户决定。脚本报错时读取第一处真实错误，区分网络、环境、源码和签名。

## 准备构建

在仓库根目录确认 `gradlew.bat` 或 `gradlew` 存在。读取 `AGENTS.md`、`app/build.gradle.kts`、`gradle/gradle-daemon-jvm.properties`，采用当前分支的 SDK 和 JDK。当前项目用 Android SDK 37 和 Gradle 的 JDK 25 工具链，实际以源码为准。

Windows 排查顺序如下。

1. 用 `java -version` 和 `.\gradlew.bat --version` 查看 Java 及 Wrapper。先复用现有 Android Studio、JDK 和 SDK。Wrapper 需要已安装的 Java 来启动，工具链下载失败时查看报错并按仓库代理设置修复。
2. 查看仓库的本地 `local.properties`、`ANDROID_HOME`，以及 Android Studio 的 SDK Manager。缺少目标平台时，指导在 SDK Manager 安装对应 Android SDK Platform、Build Tools 和 Platform-Tools。修改本地路径仅写本地配置，检查它没有进入变更。
3. 用源码里的变体选择构建命令。本地签名脚本和私有密钥可能只存在于维护者机器。新克隆一般从公开的 Gradle Wrapper 启动，签名流程见[源码定位与交付](repair.md#构建与签名)。
