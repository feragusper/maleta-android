plugins {
    id("maleta.feature.data")
}

android {
    namespace = "com.feragusper.maleta.detail.data"
}

dependencies {
    implementation(projects.features.detail.domain)
    implementation(projects.libraries.destination.data)
    implementation(projects.libraries.destination.domain)
}
