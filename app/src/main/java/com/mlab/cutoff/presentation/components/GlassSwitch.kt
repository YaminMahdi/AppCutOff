package com.mlab.cutoff.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val TrackSize = DpSize(58.dp, 28.dp)
private val ThumbSize = DpSize(36.dp, 22.dp)
private val ThumbInset = 3.dp

// Room around the track for the thumb to swell into, and a full-size touch target.
private val SwitchSize = DpSize(70.dp, 48.dp)

private const val PressedScale = 1.35f

/** How long a dragged switch waits for [GlassSwitch]'s `checked` to follow before it goes back. */
private const val ConfirmMillis = 1500L

private val ThumbGlass = GlassAppearance(
    bevelWidth = 8.dp,
    extrusion = 5.dp,
    strength = 36f,
    aberration = 10f,
    blurRadius = 0.dp,
)

/**
 * A switch with a liquid glass thumb: nearly solid at rest, it swells and clears while pressed,
 * dragged or moving, bending the track underneath.
 *
 * It hosts its own [GlassScope], so unlike other glass it can sit in scrolling content.
 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = rememberHaptics()
    val change = { on: Boolean ->
        haptics.toggle(on)
        onCheckedChange(on)
    }
    val scope = rememberCoroutineScope()
    val travelPx = with(LocalDensity.current) { (TrackSize.width - ThumbSize.width - ThumbInset * 2).toPx() }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var dragging by remember { mutableStateOf(false) }
    // Where a drag left the thumb, until `checked` catches up.
    var dropped by remember { mutableStateOf<Boolean?>(null) }

    // 0 = off, 1 = on.
    val position = remember { Animatable(if (checked) 1f else 0f) }
    LaunchedEffect(checked, dropped, dragging) {
        if (dragging) return@LaunchedEffect
        val spec = spring<Float>(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)
        dropped?.let {
            position.animateTo(if (it) 1f else 0f, spec)
            if (it != checked) delay(ConfirmMillis)
            dropped = null
        }
        position.animateTo(if (checked) 1f else 0f, spec)
    }

    val liquid by animateFloatAsState(
        targetValue = if (pressed || dragging || position.isRunning) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "liquid",
    )
    val on = position.value.coerceIn(0f, 1f)
    val offThumb = if (colors.surface.luminance() > 0.5f) Color.White else colors.onSurface

    GlassScope(
        modifier
            .size(SwitchSize)
            .draggable(
                state = rememberDraggableState { delta ->
                    scope.launch { position.snapTo((position.value + delta / travelPx).coerceIn(0f, 1f)) }
                },
                orientation = Orientation.Horizontal,
                reverseDirection = LocalLayoutDirection.current == LayoutDirection.Rtl,
                onDragStarted = { dragging = true },
                onDragStopped = {
                    val target = position.value > 0.5f
                    dropped = target
                    dragging = false
                    if (target != checked) change(target)
                },
            )
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onValueChange = change,
            )
    ) {
        Box(Modifier.size(SwitchSize), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(TrackSize)
                    .background(lerp(colors.onSurface.copy(alpha = 0.22f), colors.primary, on), CircleShape),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    Modifier
                        .offset { IntOffset((ThumbInset.toPx() + position.value * travelPx).roundToInt(), 0) }
                        .size(ThumbSize)
                        .glass(
                            cornerRadius = ThumbSize.height / 2,
                            tint = lerp(offThumb, colors.onPrimary, on)
                                .copy(alpha = lerp(0.85f, 0.2f, liquid.coerceIn(0f, 1f))),
                            scale = lerp(1f, PressedScale, liquid),
                            appearance = ThumbGlass,
                        )
                )
            }
        }
    }
}
