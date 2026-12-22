import com.android.build.api.dsl.CommonExtension

// Applied on top of maleta.android.library or maleta.android.application.
plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure<CommonExtension>("android") {
    buildFeatures.compose = true
}

dependencies {
    "implementation"(platform(catalog.library("androidx-compose-bom")))
    "implementation"(catalog.library("androidx-compose-material3"))
    "implementation"(catalog.library("androidx-compose-ui-tooling-preview"))
    "debugImplementation"(catalog.library("androidx-compose-ui-tooling"))
}
