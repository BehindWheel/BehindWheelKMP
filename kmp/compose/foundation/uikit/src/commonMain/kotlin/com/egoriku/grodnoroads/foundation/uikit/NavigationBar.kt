package com.egoriku.grodnoroads.foundation.uikit

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.egoriku.grodnoroads.foundation.core.rememberMutableState
import com.egoriku.grodnoroads.foundation.icons.GrodnoRoads
import com.egoriku.grodnoroads.foundation.icons.outlined.Map
import com.egoriku.grodnoroads.foundation.icons.outlined.Settings
import com.egoriku.grodnoroads.foundation.preview.GrodnoRoadsM3ThemePreview
import com.egoriku.grodnoroads.foundation.preview.PreviewGrodnoRoadsDarkLight

object NavigationBarDefaults {
    /** Height of the container, without margins and system bar insets */
    val ContainerHeight: Dp = NavigationItemDefaults.ContainerThickness

    /** Distance between the container and the bottom of the safe area */
    val BottomMargin: Dp = 8.dp

    /** Width of the container on wide screens, on narrow ones it takes all the available width */
    val MaxContainerWidth: Dp = 240.dp
}

/**
 * Compact icon-only navigation bar floating over the content.
 *
 * The container is centered horizontally and is up to [NavigationBarDefaults.MaxContainerWidth] wide.
 * Space it occupies below the content is [NavigationBarDefaults.ContainerHeight] plus
 * [NavigationBarDefaults.BottomMargin] on top of the system bar insets.
 */
@Composable
fun NavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.systemBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            )
            .padding(bottom = NavigationBarDefaults.BottomMargin),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = NavigationItemDefaults.ContainerMargin)
                .widthIn(max = NavigationBarDefaults.MaxContainerWidth)
                .fillMaxWidth(),
            shape = NavigationItemDefaults.ContainerShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = NavigationItemDefaults.ContainerElevation
        ) {
            Row(
                modifier = Modifier
                    .height(NavigationBarDefaults.ContainerHeight)
                    .selectableGroup()
                    .padding(horizontal = NavigationItemDefaults.IndicatorInset),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

/**
 * Icon-only navigation bar item, [label] is not displayed and is used only for accessibility.
 */
@Composable
fun RowScope.NavigationBarItem(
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
            width = NavigationItemDefaults.IndicatorLength,
            height = NavigationItemDefaults.IndicatorThickness
        ),
        modifier = modifier
            .weight(1f)
            .fillMaxHeight(),
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource
    )
}

@PreviewGrodnoRoadsDarkLight
@Composable
private fun NavigationBarPreview() = GrodnoRoadsM3ThemePreview {
    var selectedTab by rememberMutableState { 0 }

    Box(modifier = Modifier.background(Color.Blue.copy(alpha = 0.5f))) {
        NavigationBar {
            NavigationBarItem(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                icon = {
                    Icon(
                        modifier = Modifier.size(22.dp),
                        imageVector = GrodnoRoads.Outlined.Map,
                        contentDescription = null
                    )
                },
                label = "Map"
            )
            NavigationBarItem(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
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
}
