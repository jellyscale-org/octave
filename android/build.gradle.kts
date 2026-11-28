buildscript {
    dependencies {
        // AGP's built-in Kotlin is older than ours; this raises it.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
}
