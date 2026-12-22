plugins {
    id("maleta.android.library")
    id("maleta.android.hilt")
}

android {
    namespace = "com.feragusper.maleta.cache"
}

dependencies {
    testImplementation(projects.libraries.testing)
}
