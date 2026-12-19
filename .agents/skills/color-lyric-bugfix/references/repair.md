# 源码定位与交付

## 从入口找到生效点

先用 `rg` 搜用户看到的按钮文案、日志标签或开关。中文文案多在 `app/src/main/res/values-b+zh+Hans/strings.xml`。用字符串资源名反查调用者，必要时沿文件中的入口跟到写入与读取。没有 `rg` 时用 `git grep -n` 或 IDE 全局搜索。

| 现象 | 建议追踪顺序 |
| --- | --- |
| 设置项、页面、搜索框、缓存统计 | `app/src/main/java/shop/terramoor/github/io/settings/`，看页面事件、状态更新、实际读取处。改 COUI 界面前阅读仓库内 `.claude/skills/coui-app/SKILL.md` 和相关引用 |
| 流体云宽度、淡入淡出、暂停、回桌面 | `systemui/TerraMoorModule.kt` → `NativeContract.kt` → `CapsuleRuntime.kt` → `CapsuleLabels.kt`，先判断当前媒体会话、宿主视图和原生交接是否匹配，再看实际绘制 |
| 实时律动、HDR、AOD | 从设置读写跟到 SystemUI 绑定，再查采样或渲染条件和失败回退。用同一首歌对照开关前后，确认模块绘制和效果各自是否生效 |
| 歌词不动、时间轴错误、两行不符 | 先查 `lyrics/` 中的解析和时间轴，比较原始样本、解析产物、播放位置和应用到当前行的时机 |
| 自动取词、手动搜索、翻译、缓存 | 从 `settings/BuiltinLyricsPage.kt`、`settings/ManualLyricsSearch.kt` 或 `lyrics/provider/` 开始，跟到实际来源、缓存命中、候选结果和最终的发布或翻译。通用运行时在 `third_party/coloros-lyrics-providers/universal-runtime/` |
| LSPosed 未加载或仅 Release 坏 | 核对安装包名、启用作用域、日志里实际加载的包和版本。根据当前源码核对 `META-INF/xposed/java_init.list`、`scope.list`、`app/hle-provider-rules.pro`，保留既有作用域 |

把定位结果记为「触发 → 实际入口 → 出错状态 → 用户看到的现象」。例如，描述「打开 X 后回退到系统」时，先验证开关有没有同步，再看功能初始化、绘制和回退。遇到空指针，先用最初的报错栈找进入位置，查同一个异常是否打断了后面的工作。Release 栈已混淆时使用**同一次构建**的映射文件。避免给能力检测或固件匹配增加仅凭猜测的机型列表。

修复时优先沿已有调用路径更改最少代码。验证空值、关闭、解绑和回退等与改动直接相关的路径。既有测试能覆盖时运行对应测试即可。改动开关或配置读取时对照新装默认、已有配置和导入设置。

## 构建与签名

在 Windows 用下面示例按需要选择一条，其他系统使用 `./gradlew`。调整为当前 `AGENTS.md` 指定的任务。首个明确失败出现后，根据原因处理，避免反复启动同一任务。

```powershell
.\gradlew.bat :app:compilePublicReleaseKotlin
.\gradlew.bat :app:testLocalDebugUnitTest --tests '完整包名.相关测试类'
.\gradlew.bat :app:assembleLocalDebug
.\gradlew.bat :app:assemblePublicRelease
```

- `compilePublicReleaseKotlin` 检查 Kotlin 编译，生成可装 APK 需要 assemble 和适用签名。源码改动涉及 Release 缩减或入口时，使用完整的对应构建检查。
- `LocalDebug` 是独立调试包 `shop.terramoor.github.io`，用于仓库允许的专用设备或模拟器。它与正式包的包名和配置分开。做 LSPosed 验证时同一时段仅启用一个 Color lyric 模块。维护者真机按仓库规则使用匹配签名的正式包。
- `PublicRelease` 的包名是 `io.github.luckyumimi.terramoor`。Gradle 的正式版产物默认未签名。维护者环境可按 `docs/lsposed/submission.md` 的本地签名流程交付，用户不需要提供发布签名密码。发布证书指纹可用 `apksigner verify --print-certs` 核对。找不到签名输入时保留已构建成果并标明类型，可在符合约定的专用环境验证调试版。
- 如获授权在目标设备覆盖安装，先核对包名、版本号和证书，确认用户的安装数据能保留。遇到 `INSTALL_FAILED_UPDATE_INCOMPATIBLE` 或版本降级报错时保留当前安装和设置。可选路径为核对是否有匹配签名的产物，或在专用测试设备使用独立调试包。
- 涉及 Hook 时确认实际加载了新 APK，再验证。同一安装记录可与模块诊断日志比对。如果需要按当前应用提示重启系统界面或整机，先说明影响并等用户准备好。遇到重启或锁屏按[真机排查](device.md)暂停并等待恢复确认。若没有真机或正确的测试包，记录编译结果与待验证的症状，源码与产物仍然可以交付。

## 验证与交付

1. 同一款设备、同一个播放器、同一组设置，重新执行修复前的步骤。偶发问题按实际触发频率决定重复次数并记录范围。视觉效果由用户看实机，日志辅助确认实际分支。
2. 检查一个最容易受影响的相邻行为。例如切歌修复同时看播放与暂停能否正常切换，缓存修复同时看清空后是否刷新，实时律动修复同时看采样失败时歌词是否仍然显示。
3. 用 `git diff --check`、`git diff --stat` 和 `git status --short` 核对范围。回收一次性诊断代码和产物，记录验证限制，不覆盖用户之前的修改。按适用的验收约定记录本次功能影响。
4. 回复一句原因、一句改了什么、一句实际验证结果。构建成功、安装成功、确认加载和用户确认症状消失分别写清楚。存在适用 APK 时给实际路径及可安装条件，存在未完成验证时给一句小白能操作的复测说明。提交或推送按用户明确请求和 `AGENTS.md` 的格式处理。
