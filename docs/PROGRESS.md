# Progress

Working memory between sessions. Read it at the start, update it at the end, and prune
entries once they're merged. Git history is the changelog.

## Current state (2026-12-28)

- HERE and Google providers both work through build-time selection; CI builds both.
- `ktlintCheck detekt jvmTest` pass on `main` at `419811d` with the default provider.
- Agent documentation added: `AGENTS.md`, `docs/`, PR template, scaffolding skill.

## In progress

- (none)

## Blocked

- (none)

## Known issues

Found by reading the code. **None has been reproduced**: confirm one before fixing it, and
remove it here when it's resolved.

Behaviour:

1. `MapRouteScreen` calls `viewModel { }` without a key, and `NavDisplay` in `NavApp.kt` has
   no ViewModel entry decorator. A second route may reuse the first `MapRouteViewModel` and
   show the old route.
2. The back stack is `remember`ed, so Android activity recreation (e.g. a dark mode change)
   resets it to Splash, while the retained `SplashViewModel` still holds the old
   `AppNavigation`. The app may get stuck on Splash.
3. `SearchViewModel`: selecting a destination changes the observed query, which triggers
   another search and brings the results list back.
4. `SearchViewModel`: editing a query keeps the previous selection, so the route may not
   match the text. Picking the destination before the departure doesn't navigate.
   Also check that tapping a field switches to it: `FieldFocused` is sent from a `clickable`
   on an `OutlinedTextField`, which may consume the tap.
5. HERE Android search returns an empty success when `SearchEngine` can't be created, hiding
   the error, and doesn't catch a failure of `makeSharedInstance`.
6. HERE Android routing calls `first()` on a list that could be empty.
7. HERE Android `MapView` isn't destroyed when the composable leaves the screen.
8. The error screen title is always "Invalid API Key".

Unused or unfinished:

- `LocationRepository` is a fake with no consumer.
- `corePref` isn't used by the app; its platform source sets hold identical copies of three
  files, and on Desktop it writes to a new temp file on every launch.

## Next steps

- See `docs/TASKS.md`.
