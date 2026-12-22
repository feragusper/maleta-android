plugins {
    id("maleta.android.library")
    id("maleta.android.hilt")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.feragusper.maleta.destination.data"
}

dependencies {
    implementation(projects.libraries.cache)
    implementation(projects.libraries.destination.domain)
    implementation(libs.kotlinx.serialization.core)
}
