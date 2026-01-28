package com.mlab.cutoff.service

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.net.toUri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

class ShizukuService(private val context: Context) {

    // State Flow for Shizuku state
    private val _shizukuState = MutableStateFlow<ShizukuState>(ShizukuState.Unknown)
    val shizukuState: StateFlow<ShizukuState> = _shizukuState.asStateFlow()

    // State Flow for permission
    private val _permissionState = MutableStateFlow<PermissionState>(PermissionState.Unknown)
    val permissionState: StateFlow<PermissionState> = _permissionState.asStateFlow()

    // State Flow for service availability
    private val _serviceState = MutableStateFlow(ServiceState.Stopped)
    val serviceState: StateFlow<ServiceState> = _serviceState.asStateFlow()

    // Combined state for UI
    val combinedState: StateFlow<CombinedState> = combine(
        _shizukuState,
        _permissionState,
        _serviceState
    ) { shizuku, permission, service ->
        Log.d(TAG, "state=${shizuku.description}, permission=${permission.description}, service=${service.description}")
        CombinedState(shizuku, permission, service)
    }.stateIn(
        scope = CoroutineScope(Dispatchers.IO),
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CombinedState.initial()
    )

    // Coroutine scope for listener callbacks
    private val scope = CoroutineScope(Dispatchers.IO)
    private var initializationJob: Job? = null

    /**
     * Initialize the state manager
     */
    init {
        setupListeners()
        checkInitialState()
    }

    /**
     * Set up Shizuku listeners
     */
    private fun setupListeners() {
        // Sticky binder received listener
        Shizuku.addBinderReceivedListenerSticky {
            Log.d(TAG, "Shizuku binder received")
            scope.launch {
                _serviceState.value = ServiceState.Running
                checkVersionAndUpdateState()
                checkPermissionState()
            }
        }

        // Binder dead listener
        Shizuku.addBinderDeadListener {
            try {
                Log.d(TAG, "Shizuku binder dead")
                scope.launch {
                    _serviceState.value = ServiceState.Stopped
                    _permissionState.value = PermissionState.Revoked
                    updateShizukuState()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error adding binder dead listener", e)
                _serviceState.value = ServiceState.Stopped
                _permissionState.value = PermissionState.Revoked
                updateShizukuState()
            }
        }

        // Permission result listener
        Shizuku.addRequestPermissionResultListener { _, grantResult ->
            scope.launch {
                val state = if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    PermissionState.Granted
                } else {
                    PermissionState.Denied
                }
                _permissionState.value = state
                Log.d(TAG, "Permission state updated: ${state.description}")
            }
        }
    }

    /**
     * Check initial state
     */
    private fun checkInitialState() {
        // First check if Shizuku is installed
        if (!isShizukuInstalled()) {
            Log.w(TAG, "Shizuku not installed")
            _shizukuState.value = ShizukuState.NotInstalled
            return
        }

        // Update initial state based on sticky listener
        // The sticky listener will update if binder is already available
        updateShizukuState()
    }

    /**
     * Check Shizuku version and update state
     */
    private fun checkVersionAndUpdateState() {
        try {
            if (Shizuku.isPreV11()) {
                _shizukuState.value = ShizukuState.UnsupportedVersion
                Log.w(TAG, "Unsupported Shizuku version (pre-v11)")
            } else {
                Log.d(TAG, "Shizuku version: ${Shizuku.getVersion()}")
                _shizukuState.value = ShizukuState.Ready
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking Shizuku version", e)
            _shizukuState.value = ShizukuState.Error(e.message ?: "Unknown error")
        }
    }

    /**
     * Update Shizuku state based on current conditions
     */
    private fun updateShizukuState() {
        when (serviceState.value) {
            ServiceState.Running -> {
                if (Shizuku.isPreV11()) {
                    Log.w(TAG, "Unsupported Shizuku version (pre-v11)")
                    _shizukuState.value = ShizukuState.UnsupportedVersion
                } else {
                    Log.d(TAG, "Shizuku version: ${Shizuku.getVersion()}")
                    _shizukuState.value = ShizukuState.Ready
                }
            }

            ServiceState.Stopped -> {
                Log.d(TAG, "Shizuku service stopped")
                _shizukuState.value = ShizukuState.ServiceNotRunning
            }

            else -> {
                // Check if installed but not running
                if (isShizukuInstalled()) {
                    Log.w(TAG, "Shizuku not running")
                    _shizukuState.value = ShizukuState.Ready
                } else {
                    Log.w(TAG, "Shizuku not installed")
                    _shizukuState.value = ShizukuState.NotInstalled
                }
            }
        }
    }

    /**
     * Check permission state
     */
    private fun checkPermissionState() {
        try {
            val state = if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                PermissionState.Granted
            } else {
                PermissionState.Denied
            }
            Log.d(TAG, "Permission state updated: ${state.description}")
            _permissionState.value = state
        } catch (e: Exception) {
            Log.e(TAG, "Error checking permission", e)
            _permissionState.value = PermissionState.Error(e.message ?: "Unknown error")
        }
    }

    /**
     * Check if Shizuku is installed
     */
    private fun isShizukuInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo(
                SHIZUKU_PACKAGE_NAME,
                PackageManager.GET_ACTIVITIES
            ) != null
        } catch (_: PackageManager.NameNotFoundException) {
            Log.w(TAG, "Shizuku not installed")
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking Shizuku installation", e)
            false
        }
    }

    fun openShizuku() {
        val intent =
            context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE_NAME) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Log.w(TAG, "Shizuku not found")
            installShizukuFromPlayStore()
        }
    }

    fun installShizukuFromPlayStore() {
        try {
            val marketIntent =
                Intent(Intent.ACTION_VIEW, "market://details?id=$SHIZUKU_PACKAGE_NAME".toUri())
            marketIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(marketIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Error opening Play Store, falling back to browser", e)
            val intent = Intent(
                Intent.ACTION_VIEW,
                "https://play.google.com/store/apps/details?id=$SHIZUKU_PACKAGE_NAME".toUri()
            )
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        }
    }

    /**
     * Request permission from user
     */
    fun requestPermission(requestCode: Int = 0) {
        if (serviceState.value != ServiceState.Running) {
            Log.w(TAG, "Cannot request permission: Shizuku service not running")
            return
        }

        try {
            Shizuku.requestPermission(requestCode)
        } catch (e: Exception) {
            Log.e(TAG, "Error requesting permission", e)
            scope.launch {
                _permissionState.value = PermissionState.Error(e.message ?: "Unknown error")
            }
        }
    }

    /**
     * Get Shizuku version info
     */
    fun getShizukuVersion(): String? {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(
                SHIZUKU_PACKAGE_NAME,
                0
            )
            "v${packageInfo.versionName}"
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Clean up resources
     */
    fun cleanup() {
        initializationJob?.cancel()
        // Note: Shizuku listeners are managed by the library
    }

    /**
     * Check if ready to execute commands
     */
    fun isReadyForCommands(): Boolean {
        return shizukuState.value == ShizukuState.Ready &&
                permissionState.value == PermissionState.Granted &&
                serviceState.value == ServiceState.Running
    }

    companion object {
        private const val TAG = "ShizukuStateManager"
        private const val SHIZUKU_PACKAGE_NAME = "moe.shizuku.privileged.api"
    }
}
