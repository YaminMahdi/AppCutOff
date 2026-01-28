package com.mlab.cutoff

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mlab.cutoff.presentation.screens.HomeScreen
import com.mlab.cutoff.service.AppPackageService
import com.mlab.cutoff.service.CombinedState.Companion.rememberShizukuStateManager
import com.mlab.cutoff.ui.theme.CutOffTheme
import com.mlab.cutoff.utils.mapAsync

class MainActivity : ComponentActivity() {

    val viewModel by viewModels<MainViewModel>()
    var loadRealData = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CutOffTheme {
                val shizukuManager = rememberShizukuStateManager()
                val shizukuState by shizukuManager.combinedState.collectAsStateWithLifecycle()
                val preSelectedApps by viewModel.preSelectedApps.collectAsStateWithLifecycle()
                val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
                LaunchedEffect(preSelectedApps) {
                    if (preSelectedApps.isEmpty() || !loadRealData) return@LaunchedEffect
                    loadRealData = false
                    viewModel.updatePreSelected(preSelectedApps.mapAsync {
                        AppPackageService.getDetailsForPackage(this@MainActivity, it.packageName)
                    }.filterNotNull())
                }
                HomeScreen(
                    shizukuManager = shizukuManager,
                    shizukuState = shizukuState,
                    preselectedApps = preSelectedApps,
                    allApps = installedApps,
                    onAddClick = {
                        viewModel.getInstalledApps(this)
                    },
                    onToggleAppState = { app, enabled ->
                        if (enabled)
                            viewModel.enableApp(app, shizukuState)
                        else
                            viewModel.disableApp(app, shizukuState)
                    },
                    onAddPreSelectedClick = {
                        viewModel.addPreSelected(it)
                    }
                )
            }
        }
    }
}