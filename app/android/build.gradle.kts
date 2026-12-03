import com.android.build.api.variant.HostTestBuilder
import com.egoriku.grodnoroads.extension.debug
import com.egoriku.grodnoroads.extension.loadKeystore
import com.egoriku.grodnoroads.extension.provideVersionCode
import com.egoriku.grodnoroads.extension.provideVersionName
import com.egoriku.grodnoroads.extension.release

plugins {
    alias(libs.plugins.grodnoroads.application)
    alias(libs.plugins.grodnoroads.kmp.compose)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.google.services)
    alias(libs.plugins.secrets)
}

android {
    namespace = "com.egoriku.grodnoroads"

    defaultConfig {
        applicationId = "com.egoriku.grodnoroads"

        minSdk =
            libs.versions.minSdk
                .get()
                .toInt()
        compileSdk =
            libs.versions.compileSdk
                .get()
                .toInt()
        compileSdkMinor =
            libs.versions.compileSdkMinor
                .get()
                .toInt()
        targetSdk =
            libs.versions.compileSdk
                .get()
                .toInt()

        versionCode = provideVersionCode("$rootDir/config/versioning/android.properties")
        versionName = provideVersionName("$rootDir/config/versioning/android.properties")

        androidResources.localeFilters += listOf("en", "ru", "be")

        // The secrets plugin injects the real value via the variant API, which the unit test
        // manifest merger does not read; without a DSL fallback mergeDebugUnitTestManifest fails
        // on the ${MAPS_API_KEY} placeholder (required by isIncludeAndroidResources = true)
        manifestPlaceholders["MAPS_API_KEY"] = ""
    }

    signingConfigs {
        debug {
            storeFile = loadKeystore("$rootDir/config/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }

        release {
            storeFile = loadKeystore("keystore.jks", "$rootDir/config/debug.keystore")
            storePassword = System.getenv("KEY_STORE_PASSWORD") ?: "android"
            keyAlias = System.getenv("KEY_ALIAS") ?: "androiddebugkey"
            keyPassword = System.getenv("KEY_PASSWORD") ?: "android"
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }

        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// AGP 9.5: generate<Variant>ComposePreviewRunfiles fails at configuration time
// when unit tests are disabled for a variant (b/572377862)
androidComponents {
    beforeVariants {
        it.hostTests[HostTestBuilder.UNIT_TEST_TYPE]?.enable = true
    }
}

dependencies {
    implementation(projects.kmp.features.root)
    implementation(projects.kmp.compose.foundation.core)
    implementation(projects.kmp.compose.foundation.theme)
    implementation(projects.kmp.compose.resources)
    implementation(projects.kmp.shared.analytics)
    implementation(projects.kmp.shared.crashlytics)
    implementation(projects.kmp.shared.persistent)
    implementation(projects.kmp.libraries.logger)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)

    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)

    implementation(project.dependencies.platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)

    coreLibraryDesugaring(libs.desugar.jdk)
}

secrets {
    propertiesFileName = "secrets.properties"
}
