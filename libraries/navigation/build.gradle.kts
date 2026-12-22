plugins {
    id("maleta.android.library")
    id("maleta.android.compose")
}

android {
    namespace = "com.feragusper.maleta.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.ui)
}
