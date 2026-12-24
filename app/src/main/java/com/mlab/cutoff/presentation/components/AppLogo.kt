package com.mlab.cutoff.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mlab.cutoff.R
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassScope

// Gentle, so that the bevel shows without scrambling the small artwork.
private val LogoGlass = GlassAppearance(
    bevelWidth = 6.dp,
    extrusion = 2.dp,
    strength = 8f,
    aberration = 1.5f,
    blurRadius = 0.dp,
    edgeOnly = true,
)

/** The launcher icon as a glass tile, its artwork bending at the edges. */
@Composable
fun AppLogo(size: Dp, modifier: Modifier = Modifier) {
    val cornerRadius = size * 0.28f
    GlassScope(modifier.size(size)) {
        // Drawn from the icon's two layers, since Compose can't load adaptive icons.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(cornerRadius)),
            contentAlignment = Alignment.Center,
        ) {
            // Launchers show the middle 72 of the layers' 108 units.
            val layerSize = Modifier.requiredSize(size * (108f / 72f))
            Image(painterResource(R.drawable.ic_launcher_background), contentDescription = null, modifier = layerSize)
            Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = null, modifier = layerSize)
        }
        Box(Modifier.fillMaxSize().glass(cornerRadius = cornerRadius, appearance = LogoGlass))
    }
}
