package com.egoriku.grodnoroads.foundation.core

import androidx.compose.runtime.Composable

@Composable
actual fun BackHandler(
    enabled: Boolean,
    onBack: () -> Unit
) {
    // no-op
}
