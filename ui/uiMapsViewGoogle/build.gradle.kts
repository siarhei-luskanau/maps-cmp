plugins {
    id("composeMultiplatformConvention")
}
kotlin {
    android.namespace = "template.ui.maps.view.google"
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.coreCommon)
            implementation(projects.core.coreGoogleSdk)
            implementation(projects.core.coreMapRouteApi)
            implementation(projects.ui.uiMapsViewApi)
        }
        androidMain.dependencies {
            implementation(libs.google.maps.compose)
        }
    }
}
