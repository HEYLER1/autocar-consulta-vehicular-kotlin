import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val placApiKey = (localProperties.getProperty("PLACAPI_KEY") ?: "")
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")

android {
    namespace = "com.example.app_autocar"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.app_autocar"
        minSdk = 34
        targetSdk = 37
        versionCode = 44
        versionName = "1.44"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            // Teléfonos. Los emuladores x86_64 se añaden solo en debug.
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    buildTypes {
        debug {
            ndk { abiFilters += "x86_64" }
            buildConfigField("String", "PLACAPI_KEY", "\"$placApiKey\"")
        }
        release {
            buildConfigField("String", "PLACAPI_KEY", "\"\"")
            // Misma firma que las entregas anteriores, para que se instale como actualización.
            signingConfig = signingConfigs.getByName("debug")
            optimization {
                enable = true
            }
        }
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Release snapshots are immutable: bump versionName before saving the next update.
val autocarVersion = android.defaultConfig.versionName!!
val versionedApk = rootProject.layout.projectDirectory.file("dist/AUTOCAR-$autocarVersion.apk")
tasks.register<Copy>("saveVersionedApk") {
    val snapshotName = "AUTOCAR-$autocarVersion.apk"
    val snapshotFile = versionedApk.asFile
    dependsOn("assembleRelease")
    from(layout.buildDirectory.file("outputs/apk/release/app-release.apk"))
    into(rootProject.layout.projectDirectory.dir("dist"))
    rename { snapshotName }
    onlyIf("Preserve previously saved APK versions") { !snapshotFile.exists() }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.androidx.webkit)
    implementation(libs.androidx.profileinstaller)
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation(libs.onnxruntime.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
