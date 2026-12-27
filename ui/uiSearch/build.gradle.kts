import com.github.takahirom.roborazzi.ExperimentalRoborazziApi

plugins {
    id("composeMultiplatformConvention")
    id("roborazziConvention")
}

kotlin {
    android.namespace = "template.ui.search"
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.coreAddressSearchApi)
            implementation(projects.core.coreCommon)
            implementation(projects.ui.uiCommon)
        }
    }
}

@OptIn(ExperimentalRoborazziApi::class)
roborazzi.generateComposePreviewRobolectricTests.packages = listOfNotNull(kotlin.android.namespace)
