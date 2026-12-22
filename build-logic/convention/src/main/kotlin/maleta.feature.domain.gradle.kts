// Plain Kotlin, so the business rules cannot depend on Android.
plugins {
    id("maleta.jvm.library")
}

dependencies {
    implementation(project(":libraries:outcome:domain"))
    implementation(catalog.library("javax-inject"))
}
