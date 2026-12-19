// Versions des plugins : gradle/libs.versions.toml
// AGP 9 : Kotlin est intégré au plugin Android (built-in Kotlin), plus de plugin kotlin-android.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.roborazzi) apply false
}
