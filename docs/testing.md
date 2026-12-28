# Testing

## Choosing a test type

| You need to test... | Use |
|---|---|
| Logic, ViewModel, repository, REST mapping | `commonTest` |
| That the selected provider's bindings resolve | `diApp` `MapsProviderJvmTest` |
| That a screen renders correctly | `@Preview` plus screenshot tests |
| Something needing Android framework classes | `androidHostTest` (Robolectric) |
| Real activity lifecycle on a device | `app/androidApp` `androidTest` |
| iOS-only behaviour | `iosTest` |

Default to `commonTest`.

## `commonTest`

Runs on JVM and the iOS simulator. Name the class `*CommonTest`: Android host test tasks
exclude `**/*CommonTest*`, so shared tests don't run again under Robolectric.

For REST code, copy `GoogleAddressSearchRepositoryCommonTest`: it passes a Ktor
`MockEngine` to `GoogleApiClient`, uses `runTest`, and needs `ktor-client-mock` and
`kotlinx-coroutines-test` in the module's `commonTest` dependencies. For Compose, use
`androidx.compose.ui.test.v2.runComposeUiTest`.

`KoinAppCommonTest` composes the whole app but asserts nothing about its content. It
catches startup crashes, not wrong navigation.

## Screenshot tests (Roborazzi)

Applied by `id("roborazziConvention")` in `diApp`, `uiError`, `uiMapRoute` and `uiSearch`.
References are committed in each module's `src/screenshots/`.

| Platform | Source | Reference name |
|---|---|---|
| Android (Robolectric) | generated from every `@Preview`, private ones included | `...<File>Kt.<Preview>.DAY.png` / `.NIGHT.png` |
| JVM | handwritten `<Name>ScreenJvmTest` | `...<Name>ScreenJvmTest.preview.png` |
| iOS | handwritten `<Name>ScreenIosTest`, with an explicit `filePath` | `...<Name>ScreenIosTest.preview.png` |

For a new screen: add an `internal` preview with day and night `@Preview`s, copy the JVM and
iOS tests from `ui/uiSearch`, and set `generateComposePreviewRobolectricTests.packages` in
the module's build file.

```
./gradlew :ui:uiSearch:recordRoborazziJvm :ui:uiSearch:recordRoborazziAndroidHostTest -DIS_DATA_STUB_ENABLED=true
./gradlew :ui:uiSearch:verifyRoborazziJvm :ui:uiSearch:verifyRoborazziAndroidHostTest -DIS_DATA_STUB_ENABLED=true
./gradlew :ui:uiSearch:recordRoborazziIosSimulatorArm64 -DIS_DATA_STUB_ENABLED=true    # macOS only
```

- Plain `jvmTest` and `testAndroidHostTest` run these tests **without comparing images**.
  Only the `verify` tasks do.
- CI verifies JVM and Android on Linux. References recorded on macOS may differ in font
  rendering; if so, run the `Update screenshots` workflow (`screenshots.yml`), which
  re-records everything on CI and commits to the selected branch. It deletes all references
  first and commits even if a record job failed, so check that commit for deleted images.
- CI doesn't verify iOS references.
- Look at the changed images before committing them.

## `androidHostTest`

`./gradlew testAndroidHostTest -DIS_DATA_STUB_ENABLED=true`. Use the flag, as CI does:
without it the app graph uses the real key validation. Today only the generated preview
tests run here. Robolectric itself is added by `roborazziConvention`, so a module with only
the base convention must add it.

## `androidTest`

`AppAndroidTest` launches the real activity on a managed device:

```
./gradlew managedVirtualDeviceDebugAndroidTest -Pandroid.testoptions.manageddevices.emulator.gpu=swiftshader_indirect
```

## `iosTest`

`./gradlew iosSimulatorArm64Test` (macOS only) runs `commonTest` and `iosTest`. It doesn't
compile or test the Swift bridges; `./gradlew ciIos` compiles them.

## Provider coverage

Tests use the default provider unless told otherwise. After changing provider code or DI:

```
./gradlew :diApp:jvmTest -DMAPS_PROVIDER=HERE
./gradlew :diApp:jvmTest -DMAPS_PROVIDER=GOOGLE
```

## Known gaps

- `MapsProviderJvmTest` resolves only the four provider-dependent interfaces, on JVM.
  Nothing checks the whole Koin graph, or the Android and iOS bindings.
- No ViewModel tests, although `SearchViewModel` holds most of the app's logic.
- No tests for `navigation`, `uiSplash`, `uiCommon`, `uiMapsView*`, or any HERE module.
- `PrefServiceCommonTest.persistenceAcrossKoinSessions` is `@Ignore`d.
- No coverage tool is configured.
