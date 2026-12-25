# Cell to Singularity MOD 管理器（Android 原型）

这是一个 Android Studio 项目源码，不是已编译好的 APK。

## 当前实现
- 原有可拖动悬浮窗面板
- 独立存档编辑器入口
- 通过 Android 系统文件选择器导入用户主动选择的存档文件
- 解析可识别的变量记录并支持关键词筛选
- 支持编辑识别到的变量（包括科学计数法和大指数数值），并导出为新副本
- 导出时不覆盖导入的原文件

## 重要限制
- Android 应用沙箱不允许本应用直接读取 Google Play 游戏的私有目录；无 Root 时必须由用户通过系统文件选择器提供可访问的文件。
- 当前工具不会注入游戏进程，也不是游戏内置 MOD 菜单。
- 导出的存档副本是否能被游戏识别，取决于游戏版本、存档格式及游戏自身的完整性校验。尚未在真实 Android 游戏存档上验证。
- 编辑前请在游戏内保留云端同步状态，并单独备份原始存档。不要把唯一存档交给实验性工具。
- 不提供绕过服务器校验、付费验证或反作弊的功能。

## 构建
1. 用 Android Studio 打开项目文件夹。
2. 安装 Android SDK 36 和兼容的 JDK。
3. 等待 Gradle 同步。
4. 选择 Build > Build Bundle(s) / APK(s) > Build APK(s)。
5. 在手机上安装生成的 APK。

GitHub Actions 会在推送到 main 或 feature/local-resource-controls 分支时尝试构建 APK。
