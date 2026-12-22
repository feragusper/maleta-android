plugins {
    id("maleta.android.library")
}

android {
    namespace = "com.feragusper.maleta.testing"
}

dependencies {
    implementation(projects.libraries.cache)
}
