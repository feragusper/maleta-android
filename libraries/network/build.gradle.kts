plugins {
    id("maleta.android.library")
    id("maleta.android.hilt")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.feragusper.maleta.network"

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.libraries.outcome.domain)

    // Each feature declares its own API with Retrofit.
    api(libs.kotlinx.serialization.json)
    api(libs.okhttp)
    api(libs.retrofit)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit.converter.kotlinx.serialization)

    testImplementation(projects.libraries.testing)
}
