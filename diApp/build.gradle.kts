import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import org.jetbrains.kotlin.gradle.plugin.mpp.Framework
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    id("composeMultiplatformConvention")
    id("roborazziConvention")
    alias(libs.plugins.buildConfig)
}

val mapsProvider = mapsProvider { gradleLocalProperties(rootDir, providers) }

kotlin {
    android.namespace = "template.di.app"

    targets
        .withType<KotlinNativeTarget>()
        .matching { it.konanTarget.family.isAppleFamily }
        .configureEach {
            binaries.withType<Framework>().configureEach {
                export(projects.core.coreGoogleSdk)
                export(projects.core.coreHereSdk)
            }
        }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.coreAddressSearchApi)
            implementation(projects.core.coreCommon)
            implementation(projects.core.coreKeyValidationApi)
            implementation(projects.core.coreLocationApi)
            implementation(projects.core.coreLocationPlatform)
            implementation(projects.core.coreMapRouteApi)
            implementation(projects.core.corePref)
            implementation(projects.navigation)
            implementation(projects.ui.uiCommon)
            implementation(projects.ui.uiError)
            implementation(projects.ui.uiMapRoute)
            implementation(projects.ui.uiMapsViewApi)
            implementation(projects.ui.uiSearch)
            implementation(projects.ui.uiSplash)
            when (mapsProvider) {
                MapsProvider.HERE -> {
                    implementation(projects.core.coreAddressSearchHere)
                    implementation(projects.core.coreMapRouteHere)
                    implementation(projects.ui.uiMapsViewHere)
                }

                MapsProvider.GOOGLE -> {
                    implementation(projects.core.coreAddressSearchGoogle)
                    implementation(projects.core.coreMapRouteGoogle)
                    implementation(projects.ui.uiMapsViewGoogle)
                }
            }
            if (isDataStubEnabled { gradleLocalProperties(rootDir, providers) }) {
                implementation(projects.core.coreKeyValidationStub)
            } else {
                when (mapsProvider) {
                    MapsProvider.HERE -> implementation(projects.core.coreKeyValidationHere)
                    MapsProvider.GOOGLE -> implementation(projects.core.coreKeyValidationGoogle)
                }
            }
        }

        iosMain.dependencies {
            api(projects.core.coreGoogleSdk)
            api(projects.core.coreHereSdk)
        }
    }
}

buildConfig {
    packageName("template.di")
    className("MapsProviderConfig")
    useKotlinOutput {
        internalVisibility = false
    }
    buildConfigField("Boolean", "IS_GOOGLE_MAPS", "${mapsProvider == MapsProvider.GOOGLE}")
}

@OptIn(ExperimentalRoborazziApi::class)
roborazzi.generateComposePreviewRobolectricTests.packages = listOf("template.di")
