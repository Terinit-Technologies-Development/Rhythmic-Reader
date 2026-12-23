plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.terinit.rhythmicreader"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.terinit.rhythmicreader"
        minSdk = 28
        targetSdk = 36
        versionCode = 7
        versionName = "1.3.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val sharedDebugKeystore = providers.gradleProperty("rhythmicSharedDebugKeystore").orNull
    if (sharedDebugKeystore != null) {
        val keystoreFile = file(sharedDebugKeystore)
        require(keystoreFile.exists()) {
            "rhythmicSharedDebugKeystore does not exist: ${keystoreFile.absolutePath}"
        }
        signingConfigs.create("sharedQaDebug") {
            storeFile = keystoreFile
            storePassword = providers.gradleProperty("rhythmicSharedDebugStorePassword")
                .orElse("android").get()
            keyAlias = providers.gradleProperty("rhythmicSharedDebugKeyAlias")
                .orElse("androiddebugkey").get()
            keyPassword = providers.gradleProperty("rhythmicSharedDebugKeyPassword")
                .orElse("android").get()
        }
    }

    signingConfigs {
        getByName("debug") {
            val customKeystore = file("debug.keystore")
            if (customKeystore.exists()) {
                storeFile = customKeystore
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }

    buildTypes {
        getByName("debug") {
            if (sharedDebugKeystore != null) {
                signingConfig = signingConfigs.getByName("sharedQaDebug")
            }
        }
        getByName("release") {
            // Use the explicit shared ecosystem keystore when provided; else
            // fall back to local ignored debug.keystore when present.
            if (sharedDebugKeystore != null) {
                signingConfig = signingConfigs.getByName("sharedQaDebug")
            } else if (file("debug.keystore").exists()) {
                signingConfig = signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        jvmToolchain(17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.08.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.activity:activity-compose:1.13.0")

    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")

    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    implementation("androidx.pdf:pdf-compose:1.0.0-beta01")
    implementation("androidx.pdf:pdf-document-service:1.0.0-beta01")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("androidx.room:room-testing:2.8.5")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("org.mockito:mockito-core:5.14.2")
}
