package com.mlab.cutoff.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mlab.cutoff.service.CombinedState
import com.mlab.cutoff.service.PermissionState
import com.mlab.cutoff.service.ServiceState
import com.mlab.cutoff.service.ShizukuState

// --- Example enums (use yours) ---
// enum class ShizukuState { Unknown, Ready, NotInstalled, ServiceNotRunning }
// enum class PermissionState { Unknown, Granted, Denied }
// enum class ServiceState { Unknown, Running, Stopped }

@Composable
fun CombinedStateCard(
    state: CombinedState,
    modifier: Modifier = Modifier,
    onInstallShizuku: () -> Unit = {},
    onStartShizukuService: () -> Unit = {},
    onRequestPermission: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val (title, titleIcon, titleColor) = when {
        state.isReady -> Triple("Shizuku is ready", Icons.Rounded.CheckCircle, MaterialTheme.colorScheme.primary)
        state.shouldShowInstallPrompt -> Triple("Shizuku not installed", Icons.Rounded.Error, MaterialTheme.colorScheme.error)
        state.shouldShowStartServicePrompt -> Triple("Start Shizuku service", Icons.Rounded.Info, MaterialTheme.colorScheme.tertiary)
        state.canRequestPermission -> Triple("Permission required for Shizuku", Icons.Rounded.Security, MaterialTheme.colorScheme.tertiary)
        else -> Triple("Checking status…", Icons.Rounded.Info, MaterialTheme.colorScheme.onSurfaceVariant)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Header row (small + icon + text + color)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = titleIcon,
                    contentDescription = null,
                    tint = titleColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = titleColor
                )
            }

//            Spacer(Modifier.height(10.dp))
//
//            // 3 compact chips/rows (icon + label + value)
//            StatusLine(
//                icon = Icons.Rounded.Settings,
//                label = "Shizuku",
//                value = state.shizukuState.name,
//                tone = toneForShizuku(state.shizukuState)
//            )
//            Spacer(Modifier.height(6.dp))
//            StatusLine(
//                icon = Icons.Rounded.Security,
//                label = "Permission",
//                value = state.permissionState.name,
//                tone = toneForPermission(state.permissionState)
//            )
//            Spacer(Modifier.height(6.dp))
//            StatusLine(
//                icon = Icons.Rounded.PlayArrow,
//                label = "Service",
//                value = state.serviceState.name,
//                tone = toneForService(state.serviceState)
//            )

            // Actions
            val showActions =
                state.shouldShowInstallPrompt || state.shouldShowStartServicePrompt || state.canRequestPermission

            if (showActions) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        state.shouldShowInstallPrompt -> {
                            AssistChip(
                                onClick = onInstallShizuku,
                                label = { Text("Install") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Error, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                        }

                        state.shouldShowStartServicePrompt -> {
                            AssistChip(
                                onClick = onStartShizukuService,
                                label = { Text("Start service") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                        }

                        state.canRequestPermission -> {
                            AssistChip(
                                onClick = onRequestPermission,
                                label = { Text("Grant permission") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    TextButton(onClick = onOpenSettings) {
                        Text("Settings")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tone: StatusTone,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tone.color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 90.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = tone.color
        )
    }
}

private data class StatusTone(val color: Color)

@Composable
private fun toneOk() = StatusTone(MaterialTheme.colorScheme.primary)

@Composable
private fun toneWarn() = StatusTone(MaterialTheme.colorScheme.tertiary)

@Composable
private fun toneBad() = StatusTone(MaterialTheme.colorScheme.error)

@Composable
private fun toneNeutral() = StatusTone(MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun toneForShizuku(s: ShizukuState): StatusTone = when (s) {
    ShizukuState.Ready -> toneOk()
    ShizukuState.NotInstalled -> toneBad()
    ShizukuState.ServiceNotRunning -> toneWarn()
    else -> toneNeutral()
}

@Composable
private fun toneForPermission(p: PermissionState): StatusTone = when (p) {
    PermissionState.Granted -> toneOk()
    PermissionState.Denied -> toneBad()
    else -> toneNeutral()
}

@Composable
private fun toneForService(s: ServiceState): StatusTone = when (s) {
    ServiceState.Running -> toneOk()
    ServiceState.Stopped -> toneWarn()
    else -> toneNeutral()
}
