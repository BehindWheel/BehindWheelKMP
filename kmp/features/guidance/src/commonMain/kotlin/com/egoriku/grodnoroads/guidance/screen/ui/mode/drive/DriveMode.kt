package com.egoriku.grodnoroads.guidance.screen.ui.mode.drive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.unit.dp
import com.egoriku.grodnoroads.foundation.icons.GrodnoRoads
import com.egoriku.grodnoroads.foundation.icons.outlined.PinLocation
import com.egoriku.grodnoroads.foundation.icons.outlined.Undo
import com.egoriku.grodnoroads.foundation.preview.GrodnoRoadsM3ThemePreview
import com.egoriku.grodnoroads.foundation.preview.PreviewGrodnoRoads
import com.egoriku.grodnoroads.foundation.uikit.button.PrimaryCircleButton
import com.egoriku.grodnoroads.foundation.uikit.button.PrimaryInverseCircleButton
import com.egoriku.grodnoroads.foundation.uikit.button.common.Size.Large

@Composable
fun DriveMode(
    back: () -> Unit,
    modifier: Modifier = Modifier,
    openChooseLocation: () -> Unit
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .keepScreenOn()
    ) {
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PrimaryInverseCircleButton(size = Large, onClick = openChooseLocation) {
                Icon(
                    imageVector = GrodnoRoads.Outlined.PinLocation,
                    contentDescription = null
                )
            }
            PrimaryCircleButton(size = Large, onClick = back) {
                Icon(
                    imageVector = GrodnoRoads.Outlined.Undo,
                    contentDescription = null
                )
            }
        }
    }
}

@PreviewGrodnoRoads
@Composable
private fun DriveModePReviewPreview() =
    GrodnoRoadsM3ThemePreview {
        DriveMode(
            back = {},
            openChooseLocation = {}
        )
    }
