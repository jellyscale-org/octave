import java.util.Properties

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

// The format lab (README): a developer tool with its own build type, source set and application id, never in release.

/** The signing values, or a failure naming what is missing, never a value or a path. */
fun readLabSigning(): Map<String, String> {
    fun inCheckout(file: File) =
        generateSequence(file.canonicalFile.parentFile) { it.parentFile }.any { it.resolve(".git").exists() }

    val variable = "OCTAVE_SIGNING_PROPERTIES"
    val path = providers.environmentVariable(variable).orNull
    require(!path.isNullOrEmpty()) { "$variable is not set" }
    val file = File(path)
    require(file.isAbsolute && file.isFile && file.canRead()) { "$variable is not the absolute path of a readable file" }
    require(!inCheckout(file)) { "$variable names a file inside a checkout" }

    val properties = Properties().apply { file.inputStream().use(::load) }
    val values = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
        .associateWith { properties.getProperty(it)?.trim().orEmpty() }
    val missing = values.filterValues { it.isEmpty() }.keys
    require(missing.isEmpty()) { "the properties file has no ${missing.joinToString()}" }

    // Relative to the properties file, unless absolute.
    val store = file.resolveSibling(values.getValue("storeFile"))
    require(store.isFile && store.canRead()) { "storeFile does not exist or cannot be read" }
    require(!inCheckout(store)) { "storeFile is inside a checkout" }
    return values + ("storeFile" to store.path)
}

val labSigning = runCatching { readLabSigning() }

android {
    val labKey = labSigning.getOrNull()?.let { values ->
        signingConfigs.create("lab") {
            storeFile = File(values.getValue("storeFile"))
            storePassword = values.getValue("storePassword")
            keyAlias = values.getValue("keyAlias")
            keyPassword = values.getValue("keyPassword")
        }
    }
    // Not debuggable, so it installs on a physical TV.
    buildTypes.create("lab") {
        applicationIdSuffix = ".lab"
        matchingFallbacks += "release"
        signingConfig = labKey
    }
}

// Compiling needs no key; packaging does, so no unsigned lab APK is written.
val labSigningProblem = labSigning.exceptionOrNull()?.message
tasks.matching { it.name == "packageLab" }.configureEach {
    val problem = labSigningProblem
    doFirst { check(problem == null) { "No lab signing key: $problem" } }
}

dependencies { "labImplementation"(project(":player")) }
