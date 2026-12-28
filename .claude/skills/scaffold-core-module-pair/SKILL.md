---
name: scaffold-core-module-pair
description: Scaffold a new core/*Api module and its implementation module(s) in maps-cmp, either a single implementation or HERE and Google variants selected by MAPS_PROVIDER, including settings.gradle.kts, diApp dependencies and Koin registration. Use when asked to add a new core capability, repository or service module, e.g. "add a core module for traffic" or "add a geofencing service".
---

# Scaffold a core/*Api + implementation module pair

Read "Provider selection" and "Koin wiring" in `docs/architecture.md` first.

## Inputs

- **Capability**, PascalCase, e.g. `Traffic` → `coreTrafficApi`.
- **Implementation kind**:
  - *single*: one implementation for every build, named by technology, e.g.
    `coreTrafficKtor`. Model: `coreLocationApi` + `coreLocationPlatform`.
  - *per provider*: `coreTrafficHere` and `coreTrafficGoogle`. Model: `coreAddressSearch*`.

If either is unclear, ask before creating files.

Below, `<Cap>` is the PascalCase name, `<cap>` the lowercase package segment (split words
with dots, like `address.search`), and `<Impl>` / `<impl>` the implementation name.

## Steps

1. **Api module** `core/core<Cap>Api`

   `build.gradle.kts`:

   ```kotlin
   plugins {
       id("composeMultiplatformConvention")
   }
   kotlin {
       android.namespace = "template.core.<cap>.api"
       sourceSets {
           commonMain.dependencies {
               implementation(projects.core.coreCommon)
           }
       }
   }
   ```

   In `src/commonMain/kotlin/template/core/<cap>/api/`: the interface, its models, and
   `Core<Cap>ApiCommonModule`. Operations that can fail are `suspend` and return
   `CoreResult<T>`. No SDK, Ktor or DataStore dependencies.

   ```kotlin
   @Module
   @ComponentScan(value = ["template.core.<cap>.api"])
   class Core<Cap>ApiCommonModule
   ```

2. **Implementation module(s)** `core/core<Cap><Impl>`, namespace
   `template.core.<cap>.<impl>`, depending on `coreCommon` and `core<Cap>Api`. Implement the
   interface in an `@Factory internal class` (`@Single` only for shared state).
   Per-provider class names must start with `Here` or `Google` on every platform, e.g.
   `HereTrafficRepositoryJvm`: `MapsProviderJvmTest` asserts that prefix.

   - *Single*: add `Core<Cap><Impl>CommonModule` scanning `template.core.<cap>.<impl>`.
   - *Per provider*: **both** modules declare
     `template.core.<cap>.provider.Core<Cap>ProviderCommonModule`, with the same package and
     name, each scanning its own `template.core.<cap>.here` or `.google` package.
     - Google: implement in `commonMain` with `GoogleApiClient`, add `coreGoogleSdk`, and use
       `@Module(includes = [CoreGoogleSdkCommonModule::class])`. Copy the build file of
       `coreAddressSearchGoogle` for the serialization and Ktor setup.
     - HERE: add `coreHereSdk` and the Android `.aar` dependency as in
       `coreAddressSearchHere`, with one implementation each in `androidMain`, `iosMain` and
       `jvmMain`. iOS needs a Swift bridge: see "iOS bridges" in `docs/architecture.md`.

3. **`settings.gradle.kts`**: add the modules to `include(...)`, alphabetically.

4. **`diApp/build.gradle.kts`**: add the Api module to `commonMain.dependencies`. Add a
   single implementation next to it, or each variant to its branch of the first
   `when (mapsProvider)`.

5. **`diApp/src/commonMain/kotlin/template/di/DiKoinApplication.kt`**: import and list the
   Api module and the implementation (or provider) module.

6. **Resolution test**: compile safety is off, so add a check to `MapsProviderJvmTest`. For a
   per-provider capability add `koin.get<...>()` to the list there; for a single
   implementation add a plain `koin.get<...>()` call.

7. **Docs**: update the module map in `AGENTS.md` and the tables in `docs/architecture.md`.

## Verification

All must pass:

```
./gradlew ktlintFormat ktlintCheck detekt
./gradlew :diApp:jvmTest -DMAPS_PROVIDER=HERE
./gradlew :diApp:jvmTest -DMAPS_PROVIDER=GOOGLE
./gradlew :app:androidApp:assembleDebug -DMAPS_PROVIDER=HERE
./gradlew :app:androidApp:assembleDebug -DMAPS_PROVIDER=GOOGLE
```

If you added iOS code, also run `./gradlew ciIos` for each affected provider on macOS.

## Not included

Using the capability from a `ui/*` screen is a separate task. Screens depend on
`core<Cap>Api`, never on an implementation.
