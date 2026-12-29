package com.egoriku.grodnoroads.foundation.uikit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp

private const val INDICATOR_START_LENGTH_SCALE = 0.4f
private const val INDICATOR_START_THICKNESS_SCALE = 0.75f

object NavigationItemDefaults {
    /** Height of the bottom bar and width of the rail, without margins and system bar insets */
    val ContainerThickness: Dp = 56.dp

    /** Distance between the floating container and the edges of the safe area */
    val ContainerMargin: Dp = 16.dp

    val ContainerShape: Shape = RoundedCornerShape(percent = 50)

    /** Length of an item along the main axis, the indicator pill behind the selected icon fills it */
    val IndicatorLength: Dp = 72.dp

    /** Space between the container edge and the indicator pill across the main axis */
    val IndicatorInset: Dp = 8.dp
    val IndicatorThickness: Dp = ContainerThickness - IndicatorInset * 2
    val IndicatorShape: Shape = RoundedCornerShape(percent = 50)

    val ContainerElevation: Dp = 3.dp

    @Composable
    fun colors(
        iconColor: Color = MaterialTheme.colorScheme.onSurface,
        indicatorColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    ) = NavigationItemColors(
        iconColor = iconColor,
        indicatorColor = indicatorColor
    )
}

@Immutable
data class NavigationItemColors(
    val iconColor: Color,
    val indicatorColor: Color
)

/**
 * Icon-only navigation item with a pill behind the selected icon.
 *
 * [label] is not displayed and is used only for accessibility.
 */
@Composable
internal fun NavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: String,
    indicatorSize: DpSize,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: NavigationItemColors = NavigationItemDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    Box(
        modifier = modifier
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        NavigationItemIndicator(
            selected = selected,
            interactionSource = interactionSource,
            size = indicatorSize,
            color = colors.indicatorColor
        )

        CompositionLocalProvider(LocalContentColor provides colors.iconColor) {
            icon()
        }
    }
}

@Composable
private fun NavigationItemIndicator(
    selected: Boolean,
    interactionSource: InteractionSource,
    size: DpSize,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(durationMillis = 150),
        label = "navigationItemIndicator"
    )

    val isHorizontal = size.width > size.height

    Box(
        modifier = modifier
            .size(size)
            .clip(NavigationItemDefaults.IndicatorShape)
            // The indication is placed outside of the animated layer to stay visible for unselected items
            .indication(interactionSource, LocalIndication.current)
            .graphicsLayer {
                alpha = progress
                scaleX = lerp(
                    start = if (isHorizontal) INDICATOR_START_LENGTH_SCALE else INDICATOR_START_THICKNESS_SCALE,
                    stop = 1f,
                    fraction = progress
                )
                scaleY = lerp(
                    start = if (isHorizontal) INDICATOR_START_THICKNESS_SCALE else INDICATOR_START_LENGTH_SCALE,
                    stop = 1f,
                    fraction = progress
                )
            }
            .background(color)
    )
}
