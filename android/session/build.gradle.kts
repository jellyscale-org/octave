plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "dev.octave.session"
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

// The tests read the shared cases, so a changed case must run them again.
tasks.withType<Test>().configureEach {
    inputs.dir(rootDir.resolve("../shared/cases")).withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies {
    // The app takes the client from here, so its type is part of this library's interface.
    api(libs.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.okhttp.mockwebserver)
}
