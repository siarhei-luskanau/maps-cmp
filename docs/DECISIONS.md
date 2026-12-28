# Decisions

Append-only log of non-obvious architectural choices. Add an entry when a choice would
otherwise have to be re-derived, or could be silently reversed, by the next session.

The entries below were reconstructed from the code and git history in December 2026.
Where the original reason isn't recorded, the entry says so.

## Maps provider is chosen at build time, using same-named Koin modules

**Decision:** `diApp/build.gradle.kts` depends on either the HERE or the Google modules,
based on `MAPS_PROVIDER`. Both variants declare a Koin module with the same fully qualified
name, so `DiKoinApplication` stays provider-agnostic.

**Consequences:** the unselected provider's modules stay out of the Android and Desktop app.
iOS is the exception: both SDK modules are exported and the Xcode project links both SDKs.
The provider can't be switched at runtime, both variants can't share a classpath, and the
IDE only resolves the selected one from `diApp`.

**Don't "fix" the duplicate class names.** They are the mechanism.

## Google search and routing use REST, not platform SDKs

**Decision:** `coreAddressSearchGoogle` and `coreMapRouteGoogle` call the Places and Routes
APIs from `commonMain` through `GoogleApiClient`. Only the map view uses native SDKs.

**Consequences:** one implementation covers Android, iOS and Desktop, and it can be tested
with `MockEngine`. The requests don't send app identifiers, so a key restricted to an
Android or iOS app won't work for them (see `README.MD`).

## HERE on iOS goes through Swift bridges

**Decision:** Kotlin declares bridge interfaces and Swift implements them, injecting them
through `HereSdkBridgeHolder` before the UI starts.

**Why:** the HERE iOS search and routing APIs are Swift-only and not visible to Kotlin/Native
through Objective-C interop.

**Consequences:** bridge signatures use simple types and callbacks, and only `ciIos` compiles
both sides together. A cinterop for `heresdk` is also configured in `coreHereSdk`, but no
Kotlin file imports it.

## HERE SDK archives are committed as split parts

**Decision:** the archives are stored in `libs/` as 49 MB parts, then joined and extracted by
`buildSrc` at configuration time.

**Why:** not recorded. The part size suggests staying below GitHub's file size limits, and
commit `900dea8` had just disabled Git LFS in the workflows.

## `IS_DATA_STUB_ENABLED` replaces only key validation

**Decision:** the flag swaps in `coreKeyValidationStub`; search, routing and maps stay real.
CI uses it for Android host tests and screenshots, which run without credentials.

**Consequence:** despite its name, the flag doesn't give you offline demo data.
