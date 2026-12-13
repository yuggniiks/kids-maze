plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val buildNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1

android {
    namespace = "com.yug.kidsmaze"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.yug.kidsmaze"
        minSdk = 26
        targetSdk = 35
        versionCode = buildNumber
        versionName = "1.0.$buildNumber"
    }

    // One fixed key so every new APK installs over the previous one.
    signingConfigs {
        create("shared") {
            storeFile = file("../keystore/kidsmaze.jks")
            storePassword = "kidsmaze"
            keyAlias = "kidsmaze"
            keyPassword = "kidsmaze"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("shared")
        }
        debug {
            signingConfig = signingConfigs.getByName("shared")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
