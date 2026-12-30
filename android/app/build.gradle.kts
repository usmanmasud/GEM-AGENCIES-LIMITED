import java.util.Properties

plugins {
    id("com.android.application")
}

// Created when you are ready to publish. See android/README.md.
val signing = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "ng.com.gemagencieslimited.app"
    compileSdk = 37

    defaultConfig {
        // The application ID can never change after the app is on Google Play.
        applicationId = "ng.com.gemagencieslimited.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1 // increase by 1 for every Play upload
        versionName = "1.0"
    }

    if (!signing.isEmpty) {
        signingConfigs.create("release") {
            storeFile = rootProject.file(signing.getProperty("storeFile"))
            storePassword = signing.getProperty("storePassword")
            keyAlias = signing.getProperty("keyAlias")
            keyPassword = signing.getProperty("keyPassword")
        }
        buildTypes.getByName("release").signingConfig = signingConfigs.getByName("release")
    }
}
