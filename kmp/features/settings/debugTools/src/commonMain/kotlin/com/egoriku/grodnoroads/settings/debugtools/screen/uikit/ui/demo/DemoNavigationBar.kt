package com.egoriku.grodnoroads.settings.debugtools.screen.uikit.ui.demo

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.egoriku.grodnoroads.foundation.core.rememberMutableState
import com.egoriku.grodnoroads.foundation.icons.GrodnoRoads
import com.egoriku.grodnoroads.foundation.icons.outlined.Map
import com.egoriku.grodnoroads.foundation.icons.outlined.Settings
import com.egoriku.grodnoroads.foundation.preview.GrodnoRoadsM3ThemePreview
import com.egoriku.grodnoroads.foundation.preview.PreviewGrodnoRoadsDarkLight
import com.egoriku.grodnoroads.foundation.uikit.NavigationBar
import com.egoriku.grodnoroads.foundation.uikit.NavigationBarItem
import com.egoriku.grodnoroads.settings.debugtools.screen.uikit.ui.common.UIKitDemoContainer

@Composable
internal fun DemoNavigationBar(modifier: Modifier = Modifier) {
    UIKitDemoContainer(modifier = modifier, name = "NavigationBar") {
        val elements by rememberMutableState { listOf(NavElement.Map, NavElement.Settings) }
        var selected by rememberMutableState { NavElement.Map }

        NavigationBar {
            elements.forEach {
                NavigationBarItem(
                    selected = selected == it,
                    onClick = { selected = it },
                    icon = {
                        Icon(
                            imageVector =
                                when (it) {
                                    NavElement.Map -> GrodnoRoads.Outlined.Map
                                    NavElement.Settings -> GrodnoRoads.Outlined.Settings
                                },
                            contentDescription = null
                        )
                    },
                    label = {
                        Text(
                            text =
                                when (it) {
                                    NavElement.Map -> "Map"
                                    NavElement.Settings -> "Settings"
                                }
                        )
                    }
                )
            }
        }
    }
}

private enum class NavElement {
    Map,
    Settings
}

@PreviewGrodnoRoadsDarkLight
@Composable
private fun DemoNavigationBarPreview() =
    GrodnoRoadsM3ThemePreview {
        DemoNavigationBar()
    }
