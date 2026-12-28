rootProject.name = "maps-cmp"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(
    ":app:androidApp",
    ":app:desktopApp",
    ":core:coreAddressSearchApi",
    ":core:coreAddressSearchGoogle",
    ":core:coreAddressSearchHere",
    ":core:coreCommon",
    ":core:coreGoogleSdk",
    ":core:coreHereSdk",
    ":core:coreKeyValidationApi",
    ":core:coreKeyValidationGoogle",
    ":core:coreKeyValidationHere",
    ":core:coreKeyValidationStub",
    ":core:coreLocationApi",
    ":core:coreLocationPlatform",
    ":core:coreMapRouteApi",
    ":core:coreMapRouteGoogle",
    ":core:coreMapRouteHere",
    ":core:corePref",
    ":diApp",
    ":navigation",
    ":ui:uiCommon",
    ":ui:uiError",
    ":ui:uiMapRoute",
    ":ui:uiMapsViewApi",
    ":ui:uiMapsViewGoogle",
    ":ui:uiMapsViewHere",
    ":ui:uiSearch",
    ":ui:uiSplash",
)

pluginManagement {
    includeBuild("convention-plugin-multiplatform")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("android.*")
            }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("android.*")
            }
        }
        mavenCentral()
    }
}
