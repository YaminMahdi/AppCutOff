package com.mlab.cutoff.service

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext


sealed class ShizukuState {
    object Unknown : ShizukuState()
    object NotInstalled : ShizukuState()
    object UnsupportedVersion : ShizukuState()
    object ServiceNotRunning : ShizukuState()
    object Ready : ShizukuState()
    data class Error(val message: String) : ShizukuState()

    val description: String
        get() = when (this) {
            is Unknown -> "Checking Shizuku..."
            is NotInstalled -> "Shizuku not installed"
            is UnsupportedVersion -> "Unsupported Shizuku version"
            is ServiceNotRunning -> "Shizuku service not running"
            is Ready -> "Shizuku ready"
            is Error -> "Error: $message"
        }
}

sealed class PermissionState {
    object Unknown : PermissionState()
    object Granted : PermissionState()
    object Denied : PermissionState()
    object Revoked : PermissionState()
    data class Error(val message: String) : PermissionState()

    val description: String
        get() = when (this) {
            is Unknown -> "Checking permission..."
            is Granted -> "Permission granted"
            is Denied -> "Permission not granted"
            is Revoked -> "Permission revoked"
            is Error -> "Error: $message"
        }
}

enum class ServiceState {
    Running,
    Stopped;

    val description: String
        get() = when (this) {
            Running -> "Service running"
            Stopped -> "Service stopped"
        }
}

data class CombinedState(
    val shizukuState: ShizukuState,
    val permissionState: PermissionState,
    val serviceState: ServiceState
) {
    val isReady: Boolean
        get() = shizukuState == ShizukuState.Ready &&
                permissionState == PermissionState.Granted &&
                serviceState == ServiceState.Running

    val canRequestPermission: Boolean
        get() = serviceState == ServiceState.Running &&
                permissionState != PermissionState.Granted

    val shouldShowInstallPrompt: Boolean
        get() = shizukuState == ShizukuState.NotInstalled

    val shouldShowStartServicePrompt: Boolean
        get() = shizukuState == ShizukuState.ServiceNotRunning &&
                serviceState == ServiceState.Stopped

    companion object {
        fun initial(): CombinedState {
            return CombinedState(
                shizukuState = ShizukuState.Unknown,
                permissionState = PermissionState.Unknown,
                serviceState = ServiceState.Stopped
            )
        }

        @Composable
        fun rememberShizukuStateManager(): ShizukuService {
            val context = LocalContext.current
            return remember { ShizukuService(context) }
        }
    }
}