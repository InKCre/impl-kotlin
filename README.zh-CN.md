# ![CameraXbasic · Historical Android sample](.github/banner.svg)

[English](README.md) · **简体中文**

**这是历史示例。** 这个 Android 项目用 Kotlin 和 CameraX 演示如何拍照并[上传图片](IMAGE_BED_UPLOAD_IMPLEMENTATION.md)。

[当前的 InKCre 应用和 SDK](https://github.com/InKCre/.github/blob/main/profile/README.md#project-structure) · [Web 应用与剪藏](https://github.com/InKCre/impl-ts) · [Mac 应用](https://github.com/InKCre/impl-swift)

如果你要参与当前应用的开发，请从上方的项目地图选择对应仓库。维护这份示例时，可按下列步骤构建和测试。

## 构建

```sh
./gradlew assembleDebug
```

## 测试

先用 Robolectric 在本机执行单元测试，无需连接设备。

```sh
./gradlew test
```

已通过 ADB 连接 Android 设备时，可以运行设备测试。

```sh
./gradlew connectedAndroidTest
```

也可以在 Android Studio 的 **Run → Edit Configurations** 中新增配置。单元测试选择 Android JUnit，设备测试选择 Android Instrumented Tests，再指定 `app` 模块和 `com.android.example.cameraxbasic.MainInstrumentedTest`。按需选择测试类或测试方法。
