plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.sazalstudy.blockpuzzle.game2026"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sazalstudy.blockpuzzle.game2026"
        minSdk = 21
        targetSdk = 28
        versionCode = 4
        versionName = "1.3"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
