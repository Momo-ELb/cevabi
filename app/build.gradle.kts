import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
}

// Signature de release : clé d'UPLOAD Play App Signing (celle de 2018, SHA-256 B5:8A:BB:2B…).
// Valeurs lues dans keystore.properties (local, non versionné) ou dans les variables
// d'environnement (GitHub Actions). Sans elles, le bundle release sort non signé.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun signingValue(key: String): String? =
    keystoreProps.getProperty(key) ?: System.getenv(key)?.takeIf { it.isNotBlank() }

val hasUploadKey = signingValue("UPLOAD_STORE_FILE") != null

android {
    namespace = "tp.destroy.neo.cevab"
    compileSdk = 36

    defaultConfig {
        // Identique à l'app publiée en 2018 : obligatoire pour que Play accepte la mise à jour.
        applicationId = "tp.destroy.neo.cevab"
        minSdk = 24
        targetSdk = 36
        // Version publiée en 2018 : versionCode 2. Toute mise à jour doit être supérieure.
        versionCode = 3
        versionName = "3.0"

        // Les quatre langues de l'app ; n'embarque pas les traductions des bibliothèques.
        @Suppress("DEPRECATION")
        resourceConfigurations += listOf("tr", "en", "fr", "nl")
    }

    signingConfigs {
        if (hasUploadKey) {
            create("upload") {
                storeFile = file(signingValue("UPLOAD_STORE_FILE")!!)
                storePassword = signingValue("UPLOAD_STORE_PASSWORD")
                keyAlias = signingValue("UPLOAD_KEY_ALIAS")
                keyPassword = signingValue("UPLOAD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasUploadKey) {
                signingConfig = signingConfigs.getByName("upload")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests {
            // Robolectric a besoin des ressources (textes, polices, icônes) pour rendre les écrans.
            isIncludeAndroidResources = true
            all { test ->
                test.systemProperty("robolectric.graphicsMode", "NATIVE")
                test.maxHeapSize = "2g"
            }
        }
    }

    bundle {
        language {
            // Toutes les langues dans chaque split : changer la langue du téléphone ne demande pas de téléchargement.
            enableSplit = false
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Tests d'interface sur JVM : Compose UI Test + Robolectric, captures d'écran avec Roborazzi
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.roborazzi)
}
