plugins {
    id("maleta.android.application")
    id("maleta.android.compose")
    id("maleta.android.hilt")
}

android {
    namespace = "com.feragusper.maleta"

    defaultConfig {
        applicationId = "com.feragusper.maleta"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    // The data modules are only here so Hilt can find their implementations.
    implementation(projects.features.detail.data)
    implementation(projects.features.detail.presentation)
    implementation(projects.features.search.data)
    implementation(projects.features.search.presentation)
    implementation(projects.libraries.design)
    implementation(projects.libraries.navigation)

    implementation(libs.androidx.activity.compose)
}
