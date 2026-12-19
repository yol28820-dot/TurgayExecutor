plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.turgay.executor"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.turgay.executor"
        minSdk = 26
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}
