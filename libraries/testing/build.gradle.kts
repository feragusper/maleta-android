plugins {
    id("maleta.android.library")
}

android {
    namespace = "com.feragusper.maleta.testing"
}

dependencies {
    implementation(projects.libraries.cache)

    api(libs.junit4)
    api(libs.kotlinx.coroutines.test)
    api(libs.okhttp.mockwebserver)
}
