package com.egoriku.grodnoroads.settings.changelog.domain.model

enum class ChangelogPlatform(
    val query: String
) {
    Android("android"),
    Ios("ios")
}
