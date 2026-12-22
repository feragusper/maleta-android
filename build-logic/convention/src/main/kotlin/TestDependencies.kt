import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

internal fun Project.addUnitTestDependencies() {
    dependencies {
        "testImplementation"(catalog.library("junit4"))
        "testImplementation"(catalog.library("kotlinx-coroutines-test"))
        "testImplementation"(catalog.library("mockk"))
    }
}
