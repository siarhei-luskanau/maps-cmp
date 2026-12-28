# AGENTS.md

Kotlin Multiplatform + Compose Multiplatform maps app for Android / Desktop (JVM) / iOS:
search for a departure and destination address, then show the car route on a map. The maps
backend (**HERE** or **Google**) is chosen at build time. This is a routing file: quick
orientation, hard constraints, and pointers to `docs/`. Read the linked doc before doing
the thing it covers.

## Module map

```
app/androidApp                Android entry point (Activity), depends only on diApp
app/desktopApp                Desktop entry point, depends only on diApp
app/iosApp                    Xcode project: Swift SDK bridges + the framework diApp produces
diApp                         Koin graph and provider selection; the only module that depends on implementations
navigation                    Navigation3 graph: NavApp, AppRoutes, AppNavigation
ui/uiCommon                   Theme, shared Compose resources
ui/uiSplash                   Validates credentials, then routes to Search or Error
ui/uiError                    Dead-end error screen
ui/uiSearch                   Departure/destination search
ui/uiMapRoute                 Loads a route and shows it on the map
ui/uiMapsViewApi              MapsViewProvider interface, MapsConfig
ui/uiMapsView{Here,Google}    Map composable per provider
core/coreCommon               CoreResult, Location, DispatcherSet, PlatformService
core/coreAddressSearch{Api,Here,Google}
core/coreMapRoute{Api,Here,Google}
core/coreKeyValidation{Api,Here,Google,Stub}
core/coreLocation{Api,Platform}   Platform impl is a fake, and nothing consumes it yet
core/coreHereSdk              HERE credentials, iOS bridge interfaces
core/coreGoogleSdk            Google key, REST client, iOS bridge interface
core/corePref                 DataStore preferences; registered in DI, not used by the app yet
```

Screen flow: `Splash → SearchAddress → MapRoute`, or `Splash → Error`.

Dependency graph, provider switch and iOS bridges: `docs/architecture.md`. **Read it
before adding or wiring a module, or touching provider code.**

## First commands to run

```
./gradlew ktlintFormat                    # auto-fix style first
./gradlew ktlintCheck detekt lint         # static analysis gate
./gradlew jvmTest                         # fastest tests
./gradlew :app:desktopApp:jar -DMAPS_PROVIDER=GOOGLE   # buid the app; see constraint 8
```

Full list per gate: `docs/quality-gates.md`.

## Build properties

Set in `local.properties` or pass as `-D` (which wins). `-P` and environment variables are
not read.

| Property | Meaning |
|---|---|
| `MAPS_PROVIDER` | `HERE` (default) or `GOOGLE` |
| `hereAccessKeyID`, `hereAccessKeySecret` | HERE credentials |
| `googleMapsApiKey` | Google key |
| `IS_DATA_STUB_ENABLED` | `true` replaces **only key validation** with a stub that always succeeds |

## Hard constraints

1. `core/*Api` and `ui/uiMapsViewApi` hold interfaces and models only. No SDK, Ktor or
   DataStore dependencies.
2. Only `diApp` may depend on implementation modules (`*Here`, `*Google`, `*Stub`,
   `coreLocationPlatform`). `ui/*` and `navigation` use `*Api` modules. This is a
   convention: **no Gradle task checks it**, so check your own diff.
3. Apps depend only on `diApp`.
4. HERE and Google variants of a capability deliberately declare a Koin module with the
   **same fully qualified name**. Never put both on one classpath, and never rename one
   without the other. See `docs/architecture.md`.
5. A change to provider code, a shared `*Api` or `diApp` must build with both
   `-DMAPS_PROVIDER=HERE` and `-DMAPS_PROVIDER=GOOGLE`. The default build compiles only
   what HERE needs into the app.
6. Don't hand-write Koin `single { }` / `factory { }` bindings. Annotate the class
   (`@Factory`, or `@Single` for shared state), and list the Gradle module's `@Module`
   class in `DiKoinApplication`. Exception: `CoreGoogleSdkCommonModule` is included by the
   Google provider modules; listing it would break HERE builds. Koin compile safety is off,
   so a miss **only fails at runtime**.
7. Repositories return `CoreResult` instead of throwing for expected failures. Never
   swallow `CancellationException`.
8. Desktop with HERE is a stub: search always returns nothing, so you can't get past the
   search screen. To exercise the flow on desktop use `GOOGLE` with a valid key; the map
   itself is a stub on desktop with either provider.
9. Every new `core/*` or `ui/*` module applies `id("composeMultiplatformConvention")` and
   is registered in `settings.gradle.kts`. Screen modules also apply
   `id("roborazziConvention")` for screenshot tests, written exactly like that: CI finds
   them by text match.
10. Never commit `local.properties` or print its values. Keys are compiled into the
    generated `BuildConfig` / `GoogleBuildConfig`, so don't paste those either.
11. Don't hand-edit `libs/`. The `.001`, `.002`… files are the split HERE SDK archives,
    joined and extracted when Gradle configures. See `docs/architecture.md`.
12. No code comments unless one is needed to explain a regexp.
13. "Done" means the app launched on an affected target, not just that it compiles. See
    Layer 3 in `docs/quality-gates.md`.
14. One feature at a time (WIP=1). Break a large ask into rows in `docs/TASKS.md` first.

## Skills

- `.claude/skills/scaffold-core-module-pair/SKILL.md`: scaffolds a `core/*Api` module plus
  its implementation(s), including the HERE/Google variant pattern.

## Parallel agent work (git worktrees)

For independent tasks in different modules, use one worktree per task, outside the
checkout:

```
git worktree add ../maps-cmp-<task> -b <branch>
cp local.properties ../maps-cmp-<task>/
git worktree remove ../maps-cmp-<task>
```

`local.properties` is untracked, so copy it. The HERE SDK is extracted again on the first
Gradle run in each worktree. `settings.gradle.kts`, `diApp/build.gradle.kts`,
`DiKoinApplication.kt`, `NavApp.kt` and `AppNavigation.kt` are touched by almost every new
module or screen, so don't run two such tasks in parallel.

## Session exit checklist

1. `./gradlew ktlintFormat ktlintCheck detekt lint`
2. Run the tests your change touches (`docs/testing.md`).
3. Update `docs/PROGRESS.md`: remove what's finished, note what's in progress or blocked.
4. Record non-obvious architectural choices in `docs/DECISIONS.md`.
5. Remove debug code.

## Docs

- `docs/architecture.md`: module graph, provider switch, Koin wiring, iOS bridges, how to
  add a module, screen or provider.
- `docs/testing.md`: which test mechanism to use, screenshots, coverage gaps.
- `docs/quality-gates.md`: the commands CI runs, and what they don't catch.
- `docs/PROGRESS.md`: current state and known issues. Read at session start.
- `docs/DECISIONS.md`: append-only log of non-obvious choices.
- `docs/TASKS.md`: tracked work with verification commands.
- `PLAN.md`, `raw.md`: the original plan and prompt from February 2026. **Historical**:
  they predate the Google provider, and names and APIs have changed. Trust the code.
