package com.mlab.cutoff.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** A snowflake: position as a fraction of the card, size, and how it's turned. */
private class Flake(val x: Float, val y: Float, val radius: Dp, val degrees: Float)

// Settled on the ice, clear of the app's name and switch.
private val IceFlakes = listOf(
    Flake(0.03f, 0.10f, 13.dp, 10f),
    Flake(0.60f, 0.08f, 11.dp, 25f),
    Flake(0.70f, 0.80f, 16.dp, 0f),
    Flake(0.97f, 0.95f, 18.dp, 15f),
    Flake(0.22f, 1.00f, 10.dp, 40f),
)

// Falling while the card freezes. Here y is how long each one waits, as a fraction of the fall.
private val SnowFlakes = List(18) { i ->
    Flake(x = (i * 0.618f + 0.05f) % 1f, y = (i * 0.37f) % 0.45f, radius = (3 + i % 4).dp, degrees = i * 47f)
}

private const val SnowMillis = 2200

/** Color of the "Frozen" label. */
@Composable
fun frozenColor(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) Color(0xFF01579B) else Color(0xFF81D4FA)

/**
 * Covers a card in ice while [frozen], with snow falling as it freezes. The snow only plays on the
 * change, not when an already frozen card appears.
 */
@Composable
fun Modifier.frost(frozen: Boolean, cornerRadius: Dp): Modifier {
    val light = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val ice = if (light) Color(0xFF81D4FA) else Color(0xFF4FC3F7)
    val shine = if (light) Color.White else Color(0xFFB3E5FC)
    val flake = if (light) Color(0xFF0288D1) else Color.White

    val amount by animateFloatAsState(if (frozen) 1f else 0f, tween(1100), label = "frost")
    val snowfall = remember { Animatable(1f) }
    var wasFrozen by remember { mutableStateOf(frozen) }
    LaunchedEffect(frozen) {
        if (frozen && !wasFrozen) {
            wasFrozen = true
            snowfall.snapTo(0f)
            snowfall.animateTo(1f, tween(SnowMillis, easing = LinearEasing))
        } else {
            wasFrozen = frozen
            snowfall.snapTo(1f)
        }
    }

    return drawWithContent {
        if (amount > 0f) drawIce(amount, ice, shine, flake, cornerRadius)
        drawContent()
        if (snowfall.value < 1f) drawSnow(snowfall.value, flake)
    }
}

private fun DrawScope.drawIce(amount: Float, ice: Color, shine: Color, flake: Color, cornerRadius: Dp) {
    drawRect(
        Brush.linearGradient(
            0f to ice.copy(alpha = 0.45f * amount),
            0.5f to ice.copy(alpha = 0.14f * amount),
            1f to ice.copy(alpha = 0.40f * amount),
        )
    )
    // Ice creeping in from opposite corners.
    for (corner in listOf(Offset.Zero, Offset(size.width, size.height))) {
        val radius = size.height * 1.3f * amount
        drawCircle(
            Brush.radialGradient(listOf(shine.copy(alpha = 0.5f), shine.copy(alpha = 0f)), corner, radius),
            radius,
            corner,
        )
    }
    for (f in IceFlakes) {
        drawSnowflake(
            center = Offset(size.width * f.x, size.height * f.y),
            radius = f.radius.toPx() * amount,
            degrees = f.degrees + 60f * (1f - amount),
            color = flake.copy(alpha = 0.28f * amount),
        )
    }
    val width = 1.5.dp.toPx()
    drawRoundRect(
        Brush.linearGradient(listOf(shine, ice.copy(alpha = 0.5f), shine)),
        topLeft = Offset(width / 2, width / 2),
        size = size.copy(size.width - width, size.height - width),
        cornerRadius = CornerRadius(cornerRadius.toPx() - width / 2),
        style = Stroke(width),
        alpha = amount,
    )
}

private fun DrawScope.drawSnow(progress: Float, color: Color) {
    for (f in SnowFlakes) {
        val fall = (progress - f.y) / 0.55f
        if (fall !in 0f..1f) continue
        val radius = f.radius.toPx()
        val sway = sin(fall * 2 * PI.toFloat() + f.degrees) * 8.dp.toPx()
        drawSnowflake(
            center = Offset(size.width * f.x + sway, -radius + (size.height + radius * 2) * fall),
            radius = radius,
            degrees = f.degrees + fall * 180f,
            color = color.copy(alpha = 0.85f * sin(fall * PI.toFloat())),
        )
    }
}

/** Six arms, each with a pair of small branches. */
private fun DrawScope.drawSnowflake(center: Offset, radius: Float, degrees: Float, color: Color) {
    if (radius <= 0f) return
    val stroke = (radius * 0.14f).coerceAtLeast(1f)
    fun point(from: Offset, angle: Double, length: Float) =
        from + Offset(cos(angle).toFloat() * length, sin(angle).toFloat() * length)
    repeat(6) { arm ->
        val angle = Math.toRadians(degrees + arm * 60.0)
        drawLine(color, center, point(center, angle, radius), stroke, StrokeCap.Round)
        val fork = point(center, angle, radius * 0.58f)
        for (side in listOf(-PI / 4, PI / 4)) {
            drawLine(color, fork, point(fork, angle + side, radius * 0.32f), stroke, StrokeCap.Round)
        }
    }
}
