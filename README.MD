# compose-multiplatform-template

### Demos
| Android | iOS |
| :---: | :---: |
| [android.mp4](android.mp4) | [ios.mp4](ios.mp4) |

### Choose a maps provider
Supported values of `MAPS_PROVIDER` are `HERE` (default) and `GOOGLE`.
Every property below can be set in `local.properties` or passed as a `-D` Gradle argument; `-D` takes precedence.
- `local.properties`: `MAPS_PROVIDER=GOOGLE`
- command line: `./gradlew :app:androidApp:assembleDebug -DMAPS_PROVIDER=GOOGLE`

`./gradlew ciIos` forwards `MAPS_PROVIDER` to the Xcode build, but not the keys: for iOS set them in `local.properties`.
When building from Xcode, set `MAPS_PROVIDER` in `local.properties` too.

### Set your HERE SDK credentials
```properties
hereAccessKeyID=...
hereAccessKeySecret=...
```

### Set your Google Maps API key
```properties
googleMapsApiKey=...
```
Enable these APIs for the key: Maps SDK for Android, Maps SDK for iOS, Places API (New), Routes API.
Address search and routing are REST calls that do not send app identifiers, so a key restricted to an Android or iOS app will not work for them.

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
