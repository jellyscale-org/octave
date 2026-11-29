plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "dev.octave.player"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    testOptions { targetSdk = libs.versions.targetSdk.get().toInt() }
}

dependencies {
    // The app hands in the client, so its type is part of this library's interface.
    api(libs.okhttp)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.datasource.okhttp)
    // Only its subtitle view.
    implementation(libs.media3.ui)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.okhttp.mockwebserver)
}
