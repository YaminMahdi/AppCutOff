// From MaterialGlass's GlassSplitButton.kt: only the parts its other buttons share.
package dev.supergooey.materialglass.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassCorners
import dev.supergooey.materialglass.glass.sizedFor

/**
 * The glass buttons' sizes, shared by the split button, button group and
 * icon button. M3 Expressive's split button sizes (`SplitButton{XSmall…XLarge}Tokens` in
 * material3 1.5.0-alpha27), except [innerCorner]: about double M3's (Medium
 * 8dp instead of 4dp), softer and more playful at the seam, and kinder to the
 * glass bevel.
 *
 * The press is [PressShape]'s, which started here: M3 presses only the inner
 * corners (4dp → 12dp at Medium); the glass press squishes the whole piece
 * to one even rounded rect, the same direction for the inner corners.
 */
enum class GlassButtonSize(
    val height: Dp,
    val leadingStartPadding: Dp,
    val leadingEndPadding: Dp,
    val trailingPadding: Dp,
    val leadingIconSize: Dp,
    val trailingIconSize: Dp,
    val iconLabelSpacing: Dp,
    val innerCorner: Dp,
) {
    ExtraSmall(32.dp, 12.dp, 10.dp, 13.dp, 20.dp, 22.dp, 4.dp, 6.dp),
    Small(40.dp, 16.dp, 12.dp, 13.dp, 20.dp, 22.dp, 8.dp, 6.dp),
    Medium(56.dp, 24.dp, 24.dp, 15.dp, 24.dp, 26.dp, 8.dp, 8.dp),
    Large(96.dp, 48.dp, 48.dp, 29.dp, 32.dp, 38.dp, 12.dp, 12.dp),
    ExtraLarge(136.dp, 64.dp, 64.dp, 43.dp, 40.dp, 50.dp, 16.dp, 16.dp),
}

object GlassSplitButtonDefaults {
    val Gap = 4.dp

    const val CheckedDamping = 0.9f

    const val TintAlpha = 0.75f

    val Appearance = GlassAppearance(
        bevelWidth = 12.dp,
        extrusion = 4.dp,
        strength = 80f,
        aberration = 16f,
        blurRadius = 2.dp,
    )

    /** [Appearance] with the bevel and extrusion sized for [size]'s height. */
    fun appearance(size: GlassButtonSize): GlassAppearance = Appearance.sizedFor(size.height)

    /** Barely any overshoot either way. */
    fun checkedSpec(stiffness: Float = Spring.StiffnessMediumLow) = spring(
        dampingRatio = CheckedDamping,
        stiffness = stiffness,
        visibilityThreshold = 0.0001f,
    )

    /** M3's button label styles by size. */
    @Composable
    fun labelStyle(size: GlassButtonSize): TextStyle = with(MaterialTheme.typography) {
        when (size) {
            GlassButtonSize.ExtraSmall, GlassButtonSize.Small -> labelLarge
            GlassButtonSize.Medium -> titleMedium
            GlassButtonSize.Large -> headlineSmall
            GlassButtonSize.ExtraLarge -> headlineLarge
        }
    }
}

internal fun Color.withTint(tintAlpha: Float) = copy(alpha = alpha * tintAlpha)

internal fun GlassCorners.lerpTo(other: GlassCorners, t: Float) = GlassCorners(
    topStart = lerp(topStart, other.topStart, t),
    topEnd = lerp(topEnd, other.topEnd, t),
    bottomEnd = lerp(bottomEnd, other.bottomEnd, t),
    bottomStart = lerp(bottomStart, other.bottomStart, t),
)
