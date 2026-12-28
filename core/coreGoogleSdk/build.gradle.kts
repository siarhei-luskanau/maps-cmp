import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    id("composeMultiplatformConvention")
    alias(libs.plugins.buildConfig)
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {
    android.namespace = "template.core.googlesdk"
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.engine.defaults)
            implementation(projects.core.coreCommon)
        }
    }
}

buildConfig {
    packageName(kotlin.android.namespace.orEmpty())
    className("GoogleBuildConfig")
    useKotlinOutput {
        internalVisibility = false
    }
    val googleMapsApiKey = googleMapsApiKey { gradleLocalProperties(rootDir, providers) }
    buildConfigField("String", "GOOGLE_MAPS_API_KEY", "\"$googleMapsApiKey\"")
}
