## What / why

<!-- One or two sentences. Link docs/TASKS.md or docs/DECISIONS.md entries if relevant. -->

## Verification

Check the layers this change needed (see `docs/quality-gates.md`). For the rest, give a
one-line reason, e.g. "docs-only change".

- [ ] **Layer 1, static analysis**: `./gradlew ktlintFormat ktlintCheck detekt lint`
- [ ] **Layer 2, build**: affected targets build with `-DMAPS_PROVIDER=HERE` and
      `-DMAPS_PROVIDER=GOOGLE` (`ciIos` if a Swift bridge changed)
- [ ] **Layer 2b, tests**: affected test tasks pass
- [ ] **Layer 2c, screenshots**: `./gradlew verifyRoborazzi -DIS_DATA_STUB_ENABLED=true` if
      rendering changed (screen, theme, resources, preview); new references reviewed
- [ ] **Layer 3, app runs**: launched on: <!-- target and provider -->

## Checklist

- [ ] No credentials in the diff, logs or screenshots
- [ ] Only `diApp` depends on implementation modules
