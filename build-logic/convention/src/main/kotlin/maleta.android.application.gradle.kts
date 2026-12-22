plugins {
    id("com.android.application")
}

configureAndroid(android)

android {
    defaultConfig {
        targetSdk = catalog.int("targetSdk")
    }
}
