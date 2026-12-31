# ![CameraXbasic · Historical Android sample](.github/banner.svg)

**English** · [简体中文](README.zh-CN.md)

**Historical sample.** This Android project demonstrates camera capture with CameraX in Kotlin and [image uploads](IMAGE_BED_UPLOAD_IMPLEMENTATION.md).

[Current InKCre apps and SDKs](https://github.com/InKCre/.github/blob/main/profile/README.md#project-structure) · [Web app and clipper](https://github.com/InKCre/impl-ts) · [InKCre for Mac](https://github.com/InKCre/impl-swift)

If you are maintaining the sample, start with the build and tests below. For work on the current apps, follow the development guide in the relevant repository.

## Build

Build from the command line.

```sh
./gradlew assembleDebug
```

## Test

Run the unit tests with Robolectric, without a device.

```sh
./gradlew test
```

Run instrumented tests on an Android device connected via ADB.

```sh
./gradlew connectedAndroidTest
```

Alternatively, test running configurations can be added to Android Studio for convenience (and a nice UI). To do that:
1. Go to: `Run` > `Edit Configurations` > `Add New Configuration`.
1. For Robolectric select `Android JUnit`, for connected device select `Android Instrumented Tests`.
1. Select `app` module and `com.android.example.cameraxbasic.MainInstrumentedTest` class.
1. Optional: Give the run configuration a name, like `test robolectric` or `test device`
