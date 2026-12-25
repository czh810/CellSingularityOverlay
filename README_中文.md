# Cell to Singularity 悬浮窗原型

这是一个 Android Studio 项目源码，不是已经编译好的 APK。

## 当前实现
- 申请 Android 悬浮窗权限
- 启动/关闭悬浮窗
- 深色科技风面板，可拖动
- 提供熵、信息、基因、倍率、加速、自动购买等演示入口

## 重要说明
当前按钮只显示“尚未连接游戏数据”的提示，不会修改《Cell to Singularity》的资源、存档或游戏进程。Google Play 官方版的实际数据修改需要针对游戏版本进行兼容性研究；本原型没有实现绕过保护、注入或修改游戏存档的功能。

## 构建
1. 用 Android Studio 打开本文件夹。
2. 安装 Android SDK 36 和 JDK 17。
3. 等待 Gradle 同步。
4. 选择 Build > Build Bundle(s) / APK(s) > Build APK(s)。
5. 在手机上安装生成的 APK。首次使用时，在系统设置中授予“显示在其他应用上层”权限。

若 Android Studio 提示 Gradle/Android Gradle Plugin 版本不兼容，请按 Android Studio 的提示升级 Gradle Wrapper 和 Android Gradle Plugin。
