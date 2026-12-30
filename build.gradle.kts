import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.buildkonfig) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.jetbrains.compose) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.secrets) apply false
}

val ktlintPluginId =
    libs.plugins.ktlint
        .get()
        .pluginId
val ktlintVersion =
    libs.ktlint.cli
        .get()
        .version
val composeRules =
    libs.compose.rules
        .get()
        .toString()

allprojects {
    plugins.apply(ktlintPluginId)

    extensions.configure<KtlintExtension> {
        version.set(ktlintVersion)
        filter {
            exclude {
                it.file.path
                    .split('/')
                    .contains("build")
            }
        }
    }

    dependencies {
        add("ktlintRuleset", composeRules)
    }
}
