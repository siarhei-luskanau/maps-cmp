# Quality Gates

The commands CI runs (`.github/workflows/ci.yml`), and what each one misses.

## Layer 1: static analysis (`Lint` job)

```
./gradlew ktlintFormat
./gradlew ktlintCheck detekt lint
```

CI runs `ktlintFormat`, auto-commits the result to the branch, then runs the checks.

A green result covers less than it seems:

- **`detekt` skips shared code.** The plain task looks for `src/main` / `src/test`, so it is
  `NO-SOURCE` in every multiplatform module and only analyses `androidApp` and
  `desktopApp`. Per-source-set tasks such as `:ui:uiSearch:detektMetadataCommonMain` exist,
  but CI doesn't run them.
- **`lint`** only exists in `app/androidApp`.
- Nothing checks module boundaries (`AGENTS.md` constraint 2) or Swift style.

## Layer 2: build with both providers (`Build` job)

```
./gradlew assembleDebug assembleRelease -DMAPS_PROVIDER=HERE
./gradlew :app:desktopApp:jar -DMAPS_PROVIDER=HERE
./gradlew ciIos -DMAPS_PROVIDER=HERE          # macOS with Xcode
```

CI repeats each with `-DMAPS_PROVIDER=GOOGLE`. `ciIos` silently does nothing on other
systems, so success there proves nothing.

## Layer 2b: tests (`Tests` job)

```
./gradlew jvmTest
./gradlew testAndroidHostTest -DIS_DATA_STUB_ENABLED=true
./gradlew :diApp:jvmTest -DMAPS_PROVIDER=GOOGLE
./gradlew iosSimulatorArm64Test               # macOS
./gradlew managedVirtualDeviceDebugAndroidTest managedVirtualDeviceAndroidDeviceTest \
    -Pandroid.testoptions.manageddevices.emulator.gpu=swiftshader_indirect
```

Run the ones your change touches. See `docs/testing.md`.

## Layer 2c: screenshots (`VerifyScreenshot` job)

```
./gradlew verifyRoborazzi -DIS_DATA_STUB_ENABLED=true
```

CI runs the JVM and Android variants, one job per module that applies
`id("roborazziConvention")`. Locally on macOS, the umbrella task above also includes iOS.

## Layer 3: the app actually runs

Not enforced by CI, but required before calling a feature done.

| Change | Minimum check |
|---|---|
| Shared UI, navigation | `./gradlew :app:desktopApp:run -DMAPS_PROVIDER=GOOGLE` with a Google key |
| Startup only | `./gradlew :app:desktopApp:run` (HERE stops at the search screen) |
| Map view or HERE code | Android or iOS with real credentials; desktop is a stub |
| Swift bridges | Launch the iOS app |

If you lack credentials or a device, say which check was skipped. Don't report it as done.

## Where to look when a gate fails

| Gate | Where |
|---|---|
| `ktlintCheck`, `detekt`, `lint` | Console; `**/build/reports/` |
| Tests | `**/build/reports/`; on CI the `reports-<task>-<os>` artifact |
| `verifyRoborazzi` | `**/build/outputs/roborazzi/`; on CI `roborazzi-diff-<module>-<runner>` |
| "Unknown MAPS_PROVIDER" | Typo in `-DMAPS_PROVIDER` or `local.properties` |
| Koin "no definition found" at runtime | Missing annotation, or module not listed in `DiKoinApplication.kt` |
| HERE classes or `heresdk` framework not found | SDK not extracted; see "HERE SDK binaries" in `docs/architecture.md` |
