package com.egoriku.grodnoroads.foundation.uikit

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import com.egoriku.grodnoroads.foundation.icons.GrodnoRoads
import com.egoriku.grodnoroads.foundation.icons.outlined.Map
import com.egoriku.grodnoroads.foundation.icons.outlined.Settings
import com.egoriku.grodnoroads.foundation.preview.GrodnoRoadsM3ThemePreview
import com.egoriku.grodnoroads.foundation.preview.PreviewGrodnoRoadsDarkLight

object NavigationRailDefaults {
    /** Width of the container, without margins and system bar insets */
    val ContainerWidth: Dp = NavigationItemDefaults.ContainerThickness
}

/**
 * Compact icon-only navigation rail floating over the content at the start edge.
 *
 * Space it occupies before the content is [NavigationItemDefaults.ContainerMargin] twice plus
 * [NavigationRailDefaults.ContainerWidth] on top of the system bar insets.
 */
@Composable
fun NavigationRail(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.systemBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Start + WindowInsetsSides.Top)
            )
            .padding(
                start = NavigationItemDefaults.ContainerMargin,
                top = NavigationItemDefaults.ContainerMargin
            ),
        shape = NavigationItemDefaults.ContainerShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = NavigationItemDefaults.ContainerElevation
    ) {
        Column(
            modifier = Modifier
                .width(NavigationRailDefaults.ContainerWidth)
                .selectableGroup()
                .padding(vertical = NavigationItemDefaults.IndicatorInset),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

/**
 * Icon-only navigation rail item, [label] is not displayed and is used only for accessibility.
 */
@Composable
fun ColumnScope.NavigationRailItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: NavigationItemColors = NavigationItemDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    NavigationItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        label = label,
        indicatorSize = DpSize(
            width = NavigationItemDefaults.IndicatorThickness,
            height = NavigationItemDefaults.IndicatorLength
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(NavigationItemDefaults.IndicatorLength),
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource
    )
}

@PreviewGrodnoRoadsDarkLight
@Composable
private fun NavigationRailPreview() = GrodnoRoadsM3ThemePreview {
    NavigationRail {
        NavigationRailItem(
            selected = true,
            onClick = {},
            icon = {
                Icon(
                    imageVector = GrodnoRoads.Outlined.Map,
                    contentDescription = null
                )
            },
            label = "Map"
        )
        NavigationRailItem(
            selected = false,
            onClick = {},
            icon = {
                Icon(
                    imageVector = GrodnoRoads.Outlined.Settings,
                    contentDescription = null
                )
            },
            label = "Settings"
        )
    }
}
