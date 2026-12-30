package com.egoriku.grodnoroads.foundation.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.egoriku.grodnoroads.foundation.icons.GrodnoRoads

val GrodnoRoads.Outlined.Add: ImageVector
    get() {
        if (_Add != null) {
            return _Add!!
        }
        _Add =
            ImageVector
                .Builder(
                    name = "Outlined.Add",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f
                ).apply {
                    path(fill = SolidColor(Color.Black)) {
                        moveTo(19f, 13f)
                        lineTo(13f, 13f)
                        lineTo(13f, 19f)
                        lineTo(11f, 19f)
                        lineTo(11f, 13f)
                        lineTo(5f, 13f)
                        lineTo(5f, 11f)
                        lineTo(11f, 11f)
                        lineTo(11f, 5f)
                        lineTo(13f, 5f)
                        lineTo(13f, 11f)
                        lineTo(19f, 11f)
                        lineTo(19f, 13f)
                        close()
                    }
                }.build()

        return _Add!!
    }

private var _Add: ImageVector? = null
