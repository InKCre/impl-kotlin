# CameraXbasic

This historical Android sample demonstrates camera capture with CameraX in Kotlin and [image uploads](IMAGE_BED_UPLOAD_IMPLEMENTATION.md).

Looking for the current [InKCre apps](https://github.com/InKCre/.github/blob/main/profile/README.md#project-structure)? Start with the [web app and browser extension](https://github.com/InKCre/impl-ts) or [InKCre for Mac](https://github.com/InKCre/impl-swift).

## Build

To build the app directly from the command line, run:
```sh
./gradlew assembleDebug
```

## Test

Unit testing and instrumented device testing share the same code. To test the app using Robolectric, no device required, run:
```sh
./gradlew test
```

To run the same tests in an Android device connected via ADB, run:
```sh
./gradlew connectedAndroidTest
```

Alternatively, test running configurations can be added to Android Studio for convenience (and a nice UI). To do that:
1. Go to: `Run` > `Edit Configurations` > `Add New Configuration`.
1. For Robolectric select `Android JUnit`, for connected device select `Android Instrumented Tests`.
1. Select `app` module and `com.android.example.cameraxbasic.MainInstrumentedTest` class.
1. Optional: Give the run configuration a name, like `test robolectric` or `test device`
