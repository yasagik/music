# Car Music

一个面向 Android 10+ 的 Kotlin 本地音乐播放器，优先服务“手机蓝牙连接汽车音响播放本地音乐”的场景。

## 功能

- 使用 MediaStore 扫描 MP3、FLAC、WAV、AAC 本地音频。
- 使用 Android Media3 ExoPlayer 播放，并通过 MediaSessionService 暴露车机、蓝牙耳机、锁屏和通知栏媒体控制。
- Foreground media session 设计，支持后台播放和音频焦点处理。
- 蓝牙断开时暂停播放，重连后保留恢复播放能力。
- Jetpack Compose + Material 3 黑色大按钮 UI，底部导航包含播放、音乐库、歌单、设置。
- Room 保存歌曲、最近播放、收藏、歌单、播放模式和随机队列状态。
- 智能随机队列避免连续重复当前歌曲，并保存当前随机列表。

## 架构

- `data`: Room entities/DAO/database/repository。
- `scanner`: 本地音乐扫描。
- `playback`: Media3 播放服务、MediaSession、蓝牙广播处理。
- `viewmodel`: MVVM 状态和播放控制。
- `ui`: Compose 主题与驾驶友好界面。

## 构建

```bash
gradle assembleDebug
```

或在 Android Studio 中打开项目后直接运行 `app`。CI 使用 Temurin JDK 17、Gradle 8.10.2 和 Node 24 兼容版 GitHub Actions 构建 Debug APK。

## 权限

首次启动会请求本地音频读取权限；Android 13+ 会额外请求通知权限，以便显示媒体控制通知。
