plugins {
    id("composeMultiplatformConvention")
}
kotlin {
    android.namespace = "template.core.key.validation.google"
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.coreCommon)
            implementation(projects.core.coreGoogleSdk)
            implementation(projects.core.coreKeyValidationApi)
        }
    }
}
