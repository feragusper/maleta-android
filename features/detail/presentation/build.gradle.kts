plugins {
    id("maleta.feature.presentation")
}

android {
    namespace = "com.feragusper.maleta.detail.presentation"
}

dependencies {
    implementation(projects.features.detail.domain)
    implementation(projects.libraries.destination.domain)
}
