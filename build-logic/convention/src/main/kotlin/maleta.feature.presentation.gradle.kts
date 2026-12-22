plugins {
    id("maleta.android.library")
    id("maleta.android.compose")
    id("maleta.android.hilt")
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    implementation(project(":libraries:design"))
    implementation(project(":libraries:outcome:domain"))
    implementation(project(":libraries:outcome:presentation"))

    implementation(catalog.library("androidx-hilt-lifecycle-viewmodel-compose"))
    implementation(catalog.library("androidx-lifecycle-runtime-compose"))
    implementation(catalog.library("androidx-navigation3-runtime"))
    implementation(catalog.library("kotlinx-serialization-core"))

    testImplementation(project(":libraries:testing"))
}
