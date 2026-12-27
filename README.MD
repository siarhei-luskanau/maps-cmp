# compose-multiplatform-template

### Demos
| Android | iOS |
| :---: | :---: |
| [android.mp4](android.mp4) | [ios.mp4](ios.mp4) |

### Set your HERE SDK credentials
Add the following lines to `local.properties` file:
`hereAccessKeyID=...
hereAccessKeySecret=...`

### Android
To run the application on android device/emulator:
- open project in Android Studio and run imported android run configuration

To build the application bundle:
- run `./gradlew app:androidApp:assembleDebug app:androidApp:assembleRelease`
- find `.apk` file in `app/androidApp/build/outputs/apk/debug/androidApp-debug.apk`
- Run android UI tests on the virtual device: `./gradlew managedVirtualDeviceDebugAndroidTest managedVirtualDeviceAndroidDeviceTest -Pandroid.testoptions.manageddevices.emulator.gpu=swiftshader_indirect`

### Desktop
Run the desktop application: `./gradlew :app:desktopApp:run`  
Run the desktop **hot reload** application: `./gradlew :app:desktopApp:hotRun --auto`
Run desktop UI tests: `./gradlew jvmTest`

### iOS
To run the application on iPhone device/simulator:
- Open `iosApp/iosApp.xcproject` in Xcode and run standard configuration
- Or use [Kotlin Multiplatform Mobile plugin](https://plugins.jetbrains.com/plugin/14936-kotlin-multiplatform-mobile) for Android Studio
- Build iOS app: `./gradlew ciIos`
- Run iOS simulator UI tests: `./gradlew iosSimulatorArm64Test`

### Code style and linting
- launch ktlintFormat: `./gradlew ktlintFormat`
- launch ktlint, detekt and lint checks: `./gradlew ktlintCheck detekt lint`

### Screenshot Testing
Record a screenshot: `./gradlew recordRoborazzi -DIS_DATA_STUB_ENABLED=true`
Verify a screenshot: `./gradlew verifyRoborazzi -DIS_DATA_STUB_ENABLED=true`
