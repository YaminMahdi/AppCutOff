package com.mlab.cutoff.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor

/** Glass for larger panels: blurred enough that text stays readable over scrolling content. */
val PanelGlass = GlassAppearance(strength = 80f, aberration = 16f, blurRadius = 12.dp).sizedFor(72.dp)

private val ButtonGlass = GlassAppearance(strength = 80f, aberration = 16f, blurRadius = 4.dp).sizedFor(56.dp)

/**
 * Soft color pools in the theme's colors, giving the glass something to bend.
 *
 * @param baseAlpha how opaque the surface under the pools is; below 1, what's behind shows through.
 */
@Composable
fun GlassBackground(modifier: Modifier = Modifier, baseAlpha: Float = 1f) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.drawBehind {
            drawRect(colors.surface.copy(alpha = baseAlpha))
            fun pool(color: Color, x: Float, y: Float, radius: Float) {
                val center = Offset(size.width * x, size.height * y)
                val r = size.width * radius
                drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, r), r, center)
            }
            pool(colors.primary.copy(alpha = 0.45f), 0.05f, 0.04f, 0.85f)
            pool(colors.tertiary.copy(alpha = 0.40f), 1.0f, 0.34f, 0.80f)
            pool(colors.secondary.copy(alpha = 0.35f), 0.0f, 0.68f, 0.75f)
            pool(colors.primary.copy(alpha = 0.40f), 0.95f, 1.0f, 0.85f)
        }
    )
}

/**
 * A translucent card for scrolling rows. Real glass draws above everything else in its
 * scope, so it's kept to controls that stay in place.
 */
@Composable
fun FrostedCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (selected) colors.primaryContainer.copy(alpha = 0.8f) else colors.surface.copy(alpha = 0.55f),
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(colors.onSurface.copy(alpha = 0.18f), colors.onSurface.copy(alpha = 0.04f))
            )
        ),
        content = content,
    )
}

/** A glass pill button. */
@Composable
fun GlassScope.GlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    prominent: Boolean = true,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 1.06f else 1f, label = "press")
    Box(
        modifier = modifier
            .height(56.dp)
            .glass(
                cornerRadius = 28.dp,
                tint = if (prominent) colors.primary.copy(alpha = 0.8f) else colors.surface.copy(alpha = 0.6f),
                scale = scale,
                appearance = ButtonGlass,
            )
            .clickable(interactionSource, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides
                (if (prominent) colors.onPrimary else colors.onSurface).copy(alpha = if (enabled) 1f else 0.5f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon?.let { Icon(it, contentDescription = null, modifier = Modifier.size(24.dp)) }
                Text(text, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
        }
    }
}
