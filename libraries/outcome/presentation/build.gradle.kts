plugins {
    id("maleta.android.library")
    id("maleta.android.compose")
}

android {
    namespace = "com.feragusper.maleta.outcome.presentation"
}

dependencies {
    implementation(projects.libraries.design)
    implementation(projects.libraries.outcome.domain)
}
