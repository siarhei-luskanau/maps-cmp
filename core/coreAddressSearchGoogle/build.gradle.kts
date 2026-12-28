plugins {
    id("composeMultiplatformConvention")
    alias(libs.plugins.kotlinx.serialization)
}
kotlin {
    android.namespace = "template.core.address.search.google"
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(projects.core.coreAddressSearchApi)
            implementation(projects.core.coreCommon)
            implementation(projects.core.coreGoogleSdk)
        }
        commonTest.dependencies {
            implementation(libs.ktor.client.mock)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
