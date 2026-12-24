package com.mlab.cutoff.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mlab.cutoff.service.CombinedState
import dev.supergooey.materialglass.glass.GlassScope

/** The glass header: the app's logo and name, Shizuku's status and the next step to get it ready. */
@Composable
fun GlassScope.CombinedStateCard(
    state: CombinedState,
    modifier: Modifier = Modifier,
    onInstallShizuku: () -> Unit = {},
    onStartShizukuService: () -> Unit = {},
    onRequestPermission: () -> Unit = {},
) {
    val haptics = rememberHaptics()
    val colors = MaterialTheme.colorScheme
    val (title, icon, color) = when {
        state.isReady -> Triple("Shizuku is ready", Icons.Rounded.CheckCircle, colors.primary)
        state.shouldShowInstallPrompt -> Triple("Shizuku not installed", Icons.Rounded.Error, colors.error)
        state.shouldShowStartServicePrompt -> Triple("Shizuku isn't running", Icons.Rounded.Info, colors.tertiary)
        state.canRequestPermission -> Triple("Shizuku needs permission", Icons.Rounded.Security, colors.tertiary)
        else -> Triple("Checking Shizuku…", Icons.Rounded.Info, colors.onSurfaceVariant)
    }
    val action: Pair<String, () -> Unit>? = when {
        state.shouldShowInstallPrompt -> "Install" to onInstallShizuku
        state.shouldShowStartServicePrompt -> "Start" to onStartShizukuService
        state.canRequestPermission -> "Allow" to onRequestPermission
        else -> null
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(cornerRadius = 32.dp, tint = colors.surface.copy(alpha = 0.6f), appearance = PanelGlass)
            .padding(start = 18.dp, end = 24.dp, top = 18.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppLogo(52.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Cut Off",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, color = color)
            }
        }
        action?.let { (label, onClick) ->
            Button(onClick = { haptics.click(); onClick() }) { Text(label) }
        }
    }
}
