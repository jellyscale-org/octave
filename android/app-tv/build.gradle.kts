plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "dev.octave.tv"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "cloud.jellyscale.octave.dogfood"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Release only, so debug builds still install on x86 emulators.
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
        }
    }

    buildFeatures { compose = true }

    // Robolectric renders with the app's resources.
    testOptions { unitTests.isIncludeAndroidResources = true }

    // Coroutines' debugger hook; no debug tooling ships.
    packaging { resources { excludes += "DebugProbesKt.bin" } }
}

// The focus harness: in debug for the focus test, and in the two build types the benchmark module measures.
// Never in release.
val harnessBuildTypes = setOf("debug", "nonMinifiedRelease", "benchmarkRelease")

androidComponents.onVariants { variant ->
    if (variant.buildType !in harnessBuildTypes) return@onVariants
    variant.sources.kotlin?.addStaticSourceDirectory("src/harness/kotlin")
    variant.sources.manifests.addStaticManifestFile("src/harness/AndroidManifest.xml")
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.foundation)
    implementation(project(":design"))
    implementation(libs.activity.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.viewmodel.navigation3)
    implementation(libs.datastore.preferences)
    implementation(libs.profileinstaller)
    baselineProfile(project(":app-tv:baselineprofile"))

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
