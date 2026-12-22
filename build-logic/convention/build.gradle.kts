plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.gradlePlugin.android)
    implementation(libs.gradlePlugin.compose.compiler)
    implementation(libs.gradlePlugin.hilt)
    implementation(libs.gradlePlugin.kotlin)
    implementation(libs.gradlePlugin.kotlin.serialization)
    implementation(libs.gradlePlugin.ksp)
}
