package com.egoriku.grodnoroads.foundation.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.egoriku.grodnoroads.foundation.icons.GrodnoRoads

val GrodnoRoads.Outlined.Play: ImageVector
    get() {
        if (_Play != null) {
            return _Play!!
        }
        _Play =
            ImageVector
                .Builder(
                    name = "Outlined.Play",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f
                ).apply {
                    path(fill = SolidColor(Color.Black)) {
                        moveTo(12f, 2f)
                        curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                        curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                        curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                        curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                        close()
                        moveTo(9.5f, 16.5f)
                        lineTo(9.5f, 7.5f)
                        lineTo(16.5f, 12f)
                        lineTo(9.5f, 16.5f)
                        close()
                    }
                }.build()

        return _Play!!
    }

private var _Play: ImageVector? = null
