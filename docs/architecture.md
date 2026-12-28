# Architecture

## Dependency direction

```
app/*  →  diApp  →  implementations (*Here | *Google | *Stub | *Platform)  →  *Api
             ↘  navigation  →  ui/* screens  →  *Api
```

`diApp` is the only module that sees implementations. This is a convention that currently
holds, not something Gradle enforces.

| Module | Project dependencies |
|---|---|
| `androidApp`, `desktopApp` | `diApp` |
| `diApp` | `navigation`, all `ui/*` screens, `uiCommon`, all `*Api`, `coreCommon`, `coreLocationPlatform`, `corePref`, and the selected provider's modules, with `coreKeyValidationStub` replacing the provider's key validation when stubbed. In `iosMain` only: `coreHereSdk` and `coreGoogleSdk`, both exported |
| `navigation` | `coreAddressSearchApi`, `uiCommon`, `uiError`, `uiMapRoute`, `uiMapsViewApi`, `uiSearch`, `uiSplash` |
| `uiSplash` | `coreCommon`, `coreKeyValidationApi`, `uiCommon` |
| `uiSearch` | `coreCommon`, `coreAddressSearchApi`, `uiCommon` |
| `uiMapRoute` | `coreCommon`, `coreLocationApi`, `coreMapRouteApi`, `uiCommon`, `uiMapsViewApi` |
| `uiError` | `uiCommon` |
| `uiMapsViewApi` | `coreCommon`, `coreLocationApi`, `coreMapRouteApi` |
| `uiMapsView{Here,Google}` | `coreCommon`, matching SDK module, `coreMapRouteApi`, `uiMapsViewApi` |
| `core{AddressSearch,KeyValidation,MapRoute}{Here,Google}` | `coreCommon`, matching SDK module, matching `*Api` |
| `coreKeyValidationStub` | `coreCommon`, `coreKeyValidationApi` |
| `coreLocationPlatform` | `coreCommon`, `coreLocationApi` |
| `coreLocationApi` | `coreCommon`, `coreMapRouteApi` |
| other `*Api`, `coreGoogleSdk`, `corePref` | `coreCommon` |
| `coreCommon`, `coreHereSdk`, `uiCommon` | none |

Targets are `android`, `jvm`, `iosArm64` and `iosSimulatorArm64`, set by
`composeMultiplatformConvention` in the included build `convention-plugin-multiplatform/`.
Versions live in `gradle/libs.versions.toml`.

## What is real and what is a stub

| Capability | HERE Android | HERE iOS | HERE Desktop | Google (all) |
|---|---|---|---|---|
| Address search | SDK | SDK via Swift bridge | **always empty** | REST (Places API) |
| Car route | SDK | SDK via Swift bridge | **empty route** | REST (Routes API) |
| Key validation | creates the SDK engine | **always succeeds** | **always succeeds** | only checks the key is not blank |
| Map view | SDK | SDK via Swift bridge | **text stub** | SDK on Android and iOS, **text stub** on Desktop |

So a passing Splash screen doesn't prove that a key works. `NativeLocationRepository` is
fake on every platform (`flowOf(null)`, permission `Granted`), has no consumer, and no
location permission is declared. The `currentLocation` in `MapsConfig` is really the
departure address.

## Provider selection

`MAPS_PROVIDER` is read by `mapsProvider()` in
`buildSrc/src/main/kotlin/LocalPropertiesUtils.kt`. An unknown value fails the build.
`diApp/build.gradle.kts` then picks which implementation modules to depend on.

The variants are interchangeable because each declares a Koin module with the same fully
qualified name, but scans its own package:

```
template.core.address.search.provider.CoreAddressSearchProviderCommonModule
template.core.map.route.provider.CoreMapRouteProviderCommonModule
template.core.key.validation.provider.CoreKeyValidationProviderCommonModule   (also in *Stub)
template.ui.maps.view.provider.UiMapsViewProviderCommonModule
```

`DiKoinApplication` imports those names and never changes with the provider. The cost is
that two variants can't share a classpath: that means duplicate classes.

`diApp` also generates `MapsProviderConfig.IS_GOOGLE_MAPS`, used by `iosApp.swift` and
`MapsProviderJvmTest`.

For iOS, `ciIos` passes `MAPS_PROVIDER` to `xcodebuild`, and the Xcode script phase
forwards it to Gradle. Keys are **not** forwarded, so set them in `local.properties`. The
Xcode project links both SDKs whichever provider is selected.

## Koin wiring

Uses the Koin compiler plugin and annotations.

- Each Gradle module that provides bindings has a class with `@Module` and
  `@ComponentScan("<its package>")`, e.g. `SearchCommonModule`.
- `diApp/src/commonMain/kotlin/template/di/DiKoinApplication.kt` lists these classes in
  `@KoinApplication(modules = [...])`. **A module that is neither listed nor included by a
  listed one isn't scanned.** `CoreGoogleSdkCommonModule` is included by the Google provider
  modules through `@Module(includes = ...)`. Don't list it: `diApp` can't see it in HERE
  builds outside iOS.
- Repositories, providers and ViewModels are `@Factory`; shared services use `@Single`.
- Navigation callbacks and route arguments are `@InjectedParam`, passed through
  `parametersOf(...)` in `NavApp.kt`. They are positional: keep the order in sync with the
  ViewModel constructor.
- `compileSafety = false` in the convention plugin, so a missing binding fails at runtime.
- `KoinApp()` starts Koin and shows `NavApp()`. All three apps go through it.

## Screens and navigation

A feature module `ui/ui<Name>` contains `<Name>Screen`, `<Name>ViewModel`,
`<Name>ViewState`, `<Name>ViewEvent`, `<Name>NavigationCallback` and
`<Name>CommonModule`. Copy `ui/uiSearch`. (`uiError` is stateless and has no ViewModel.)

- `<Name>Screen` takes a `viewModelProvider` lambda, then delegates to an internal
  `<Name>Content(viewStateFlow, onEvent)`. Previews and screenshots use `Content`.
- State is exposed with an explicit backing field:
  `val viewState: StateFlow<X>` followed by `field = MutableStateFlow(...)`.
- Input goes through `onEvent(event)`. Navigation is a direct call on the callback.
- `AppNavigation` implements every callback by mutating the Navigation3 back stack.
- Routes are `@Serializable` members of `AppRoutes` in `NavApp.kt`.

| From | To | When |
|---|---|---|
| Splash | SearchAddress (Splash removed) | credentials valid |
| Splash | Error (Splash removed) | credentials invalid; no way out |
| SearchAddress | MapRoute | a destination is picked while a departure is already picked |
| MapRoute | SearchAddress | top bar arrow or system back |

## iOS bridges

The HERE iOS SDK is Swift-only for search and routing, so Kotlin can't call it directly.
Kotlin declares an interface in `iosMain`, Swift implements it, and Swift stores the
instance in a holder:

| Kotlin interface | Holder | Swift implementation |
|---|---|---|
| `HereSearchBridge`, `HereRouteBridge`, `HereMapsViewBridge` | `HereSdkBridgeHolder` | `HereBridge.swift` |
| `GoogleMapsViewBridge` | `GoogleSdkBridgeHolder` | `GoogleBridge.swift` |

`App.init()` in `iosApp.swift` initializes the selected SDK and fills its holder. If that
fails the holder stays empty: HERE search returns "HERE SDK not initialized" and the map
shows a fallback text. After changing a bridge interface, update the Swift side and run
`./gradlew ciIos`. No other gate compiles the Swift code.

Google needs only the map bridge, because its search and routing are REST calls in
`commonMain` through `GoogleApiClient`.

## Credentials

- HERE: generated `template.core.heresdk.BuildConfig`, read by the Android implementations
  and by `iosApp.swift`.
- Google: generated `template.core.googlesdk.GoogleBuildConfig`, used for REST and iOS;
  the Android map gets it through a manifest placeholder in `app/androidApp`.

## HERE SDK binaries

`libs/` holds the SDK archives split into numbered parts. The root `build.gradle.kts` calls
`buildSrc/src/main/kotlin/HereLibsUtil.kt` at configuration time to join and extract them;
the results are git-ignored. To upgrade: replace the archives and `SDK_VERSION` together,
delete the extracted `libs/heresdk-explore-android/` and `libs/heresdk-explore-ios/`
(extraction is skipped while they exist), and build both platforms.

## Errors

`CoreResult` is `Success(result)` or `Failure(error)`. `GoogleApiClient` converts I/O,
serialization and HTTP errors; the HERE implementations convert SDK errors. ViewModels
show `error.message`.

## Adding a core capability

Use the `scaffold-core-module-pair` skill. In short: create the `*Api` and implementation
modules with their Koin module classes, then register them in `settings.gradle.kts`,
`diApp/build.gradle.kts` and `DiKoinApplication.kt`.

## Adding a screen

1. Create `ui/ui<Name>`, copying `ui/uiSearch/build.gradle.kts` (including its last line,
   which tells Roborazzi which package to scan). Register it in `settings.gradle.kts`.
2. Add the files listed under "Screens and navigation".
3. Add the dependency to `diApp/build.gradle.kts` and `navigation/build.gradle.kts`.
4. Add `<Name>CommonModule` to `DiKoinApplication.kt`.
5. Add the route and `entry<>` in `NavApp.kt`; implement the callback in `AppNavigation.kt`.
6. Add screenshot tests (`docs/testing.md`).

## Adding a maps provider

1. Add the value to `MapsProvider` and a credential reader in `LocalPropertiesUtils.kt`.
2. Create the SDK, address search, map route, key validation and maps view modules. The last
   four declare the shared `provider` module names listed above.
3. Extend both `when (mapsProvider)` blocks in `diApp/build.gradle.kts`, and the iOS
   `export` / `api` lists.
4. Replace the boolean `IS_GOOGLE_MAPS`, which can't express a third provider, and update
   `iosApp.swift` and `MapsProviderJvmTest`.
5. Add iOS bridges and the SDK to the Xcode project, plus any Android manifest entries.
6. In `.github/workflows/ci.yml`, add the provider to the `Build` matrix and a
   `:diApp:jvmTest -DMAPS_PROVIDER=<NEW>` entry to `Tests`.
