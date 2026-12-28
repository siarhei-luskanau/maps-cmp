# Tasks

Tracked work as `description | verification command | state`. States: `proposed`,
`not_started`, `active`, `passing`. At most one row is `active`. Prune rows once merged.

`proposed` rows were suggested while writing the agent docs and haven't been approved. Ask
before starting one.

| Description | Verification command | State |
|---|---|---|
| Confirm and fix the stale route on a second search (`docs/PROGRESS.md` issue 1) | new test in `diApp` or `navigation`, then `./gradlew jvmTest` | proposed |
| Add `SearchViewModel` tests, covering issues 3 and 4 | `./gradlew :ui:uiSearch:jvmTest` | proposed |
| Make `detekt` analyse the multiplatform source sets | `./gradlew detekt --rerun-tasks` shows no `NO-SOURCE` for shared modules | proposed |
| Add a `checkModuleBoundaries` task so only `diApp` can depend on implementation modules, as in compose-multiplatform-template | `./gradlew checkModuleBoundaries` | proposed |
