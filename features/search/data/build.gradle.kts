plugins {
    id("maleta.feature.data")
}

android {
    namespace = "com.feragusper.maleta.search.data"
}

dependencies {
    implementation(projects.features.search.domain)
    implementation(projects.libraries.destination.data)
    implementation(projects.libraries.destination.domain)
}
