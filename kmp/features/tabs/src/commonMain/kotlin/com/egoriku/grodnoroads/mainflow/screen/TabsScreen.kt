package com.egoriku.grodnoroads.mainflow.screen

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Icon
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.router.stack.ChildStack
import com.egoriku.grodnoroads.appsettings.screen.AppSettingsScreen
import com.egoriku.grodnoroads.eventreporting.screen.EventReportingScreen
import com.egoriku.grodnoroads.extensions.decompose.onChild
import com.egoriku.grodnoroads.foundation.core.animation.HorizontalSlideAnimatedVisibility
import com.egoriku.grodnoroads.foundation.core.animation.VerticalSlideAnimatedVisibility
import com.egoriku.grodnoroads.foundation.core.isExpandedScreenWidth
import com.egoriku.grodnoroads.foundation.core.rememberMutableState
import com.egoriku.grodnoroads.foundation.uikit.NavigationBar
import com.egoriku.grodnoroads.foundation.uikit.NavigationBarDefaults
import com.egoriku.grodnoroads.foundation.uikit.NavigationBarItem
import com.egoriku.grodnoroads.foundation.uikit.NavigationItemDefaults
import com.egoriku.grodnoroads.foundation.uikit.NavigationRail
import com.egoriku.grodnoroads.foundation.uikit.NavigationRailDefaults
import com.egoriku.grodnoroads.foundation.uikit.NavigationRailItem
import com.egoriku.grodnoroads.guidance.screen.GuidanceScreen
import com.egoriku.grodnoroads.mainflow.domain.TabsComponent
import com.egoriku.grodnoroads.mainflow.domain.TabsComponent.Child
import org.jetbrains.compose.resources.stringResource

private val VerticalNavigationBarHeight: Dp = NavigationBarDefaults.ContainerHeight + NavigationBarDefaults.BottomMargin
private val HorizontalNavigationBarWidth: Dp =
    NavigationItemDefaults.ContainerMargin + NavigationRailDefaults.ContainerWidth + NavigationItemDefaults.ContainerMargin

@Composable
fun TabsScreen(
    tabsComponent: TabsComponent,
    modifier: Modifier = Modifier
) {
    val childStack by tabsComponent.childStack.collectAsState()

    Box(modifier = modifier) {
        when {
            currentWindowAdaptiveInfoV2().windowSizeClass.isExpandedScreenWidth() -> {
                HorizontalOrientationLayout(
                    childStack = { childStack },
                    onSelectTab = tabsComponent::onSelectTab,
                    activeIndex = { childStack.active.instance.index }
                )
            }
            else -> {
                VerticalOrientationLayout(
                    childStack = { childStack },
                    onSelectTab = tabsComponent::onSelectTab,
                    activeIndex = { childStack.active.instance.index }
                )
            }
        }

        val childSlot by tabsComponent.childSlot.collectAsState()
        childSlot.onChild {
            EventReportingScreen(
                onClose = tabsComponent::closeReporting,
                onReport = tabsComponent::processReporting
            )
        }
    }
}

@Composable
private fun VerticalOrientationLayout(
    childStack: () -> ChildStack<*, Child>,
    activeIndex: () -> Int,
    onSelectTab: (Int) -> Unit
) {
    val bottomNavItems = remember { listOf(Screen.Map, Screen.AppSettings) }
    var isShowBottomBar by rememberMutableState { true }

    val bottomPadding by animateDpAsState(
        targetValue = if (isShowBottomBar) VerticalNavigationBarHeight else 0.dp,
        label = "bottomPadding"
    )

    val contentPadding = WindowInsets
        .systemBars
        .add(WindowInsets(bottom = bottomPadding))
        .asPaddingValues()

    Box(modifier = Modifier.fillMaxSize()) {
        Children(
            modifier = Modifier.fillMaxSize(),
            stack = childStack()
        ) { created ->
            when (val child = created.instance) {
                is Child.Guidance -> {
                    GuidanceScreen(
                        contentPadding = contentPadding,
                        component = child.component,
                        onBottomNavigationVisibilityChange = { isShowBottomBar = it }
                    )
                }
                is Child.AppSettings -> {
                    AppSettingsScreen(
                        contentPadding = contentPadding,
                        settingsComponent = child.component
                    )
                }
            }
        }

        VerticalSlideAnimatedVisibility(
            visible = isShowBottomBar,
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        selected = screen.index == activeIndex(),
                        onClick = { onSelectTab(screen.index) },
                        icon = {
                            Icon(
                                modifier = Modifier.size(screen.size),
                                imageVector = screen.imageVector,
                                contentDescription = null
                            )
                        },
                        label = stringResource(screen.stringResource)
                    )
                }
            }
        }
    }
}

@Composable
private fun HorizontalOrientationLayout(
    childStack: () -> ChildStack<*, Child>,
    activeIndex: () -> Int,
    onSelectTab: (Int) -> Unit
) {
    val bottomNavItems = remember { listOf(Screen.Map, Screen.AppSettings) }
    var isHideBottomBar by rememberMutableState { true }

    val leftPadding by animateDpAsState(
        targetValue = if (isHideBottomBar) HorizontalNavigationBarWidth else 0.dp,
        label = "leftPadding"
    )

    val contentPadding = WindowInsets.safeDrawing
        .add(WindowInsets(left = leftPadding))
        .asPaddingValues()

    Box(modifier = Modifier.fillMaxSize()) {
        Children(
            modifier = Modifier.fillMaxSize(),
            stack = childStack()
        ) { created ->
            when (val child = created.instance) {
                is Child.Guidance ->
                    GuidanceScreen(
                        contentPadding = contentPadding,
                        component = child.component,
                        onBottomNavigationVisibilityChange = { isHideBottomBar = it }
                    )
                is Child.AppSettings -> {
                    AppSettingsScreen(
                        contentPadding = contentPadding,
                        settingsComponent = child.component
                    )
                }
            }
        }

        HorizontalSlideAnimatedVisibility(isHideBottomBar) {
            NavigationRail {
                bottomNavItems.forEach { screen ->
                    NavigationRailItem(
                        selected = screen.index == activeIndex(),
                        onClick = { onSelectTab(screen.index) },
                        icon = {
                            Icon(
                                imageVector = screen.imageVector,
                                contentDescription = null
                            )
                        },
                        label = stringResource(screen.stringResource)
                    )
                }
            }
        }
    }
}
