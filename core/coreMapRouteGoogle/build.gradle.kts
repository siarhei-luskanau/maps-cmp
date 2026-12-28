plugins {
    id("composeMultiplatformConvention")
    alias(libs.plugins.kotlinx.serialization)
}
kotlin {
    android.namespace = "template.core.map.route.google"
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(projects.core.coreCommon)
            implementation(projects.core.coreGoogleSdk)
            implementation(projects.core.coreMapRouteApi)
        }
        commonTest.dependencies {
            implementation(libs.ktor.client.mock)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
