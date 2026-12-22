plugins {
    id("maleta.android.library")
    id("maleta.android.hilt")
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    implementation(project(":libraries:cache"))
    implementation(project(":libraries:network"))
    implementation(project(":libraries:outcome:domain"))

    testImplementation(project(":libraries:testing"))
}
