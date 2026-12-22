import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project

/** What every Android module has in common, whether it is the app or a library. */
internal fun Project.configureAndroid(android: CommonExtension) {
    android.compileSdk {
        version = release(catalog.int("compileSdk")) {
            minorApiLevel = catalog.int("compileSdkMinor")
        }
    }
    android.defaultConfig.minSdk = catalog.int("minSdk")
}
