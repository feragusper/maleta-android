plugins {
    id("maleta.feature.presentation")
}

android {
    namespace = "com.feragusper.maleta.search.presentation"
}

dependencies {
    implementation(projects.features.search.domain)
    implementation(projects.libraries.destination.domain)
}
