package com.mlab.cutoff.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mlab.cutoff.presentation.components.CombinedStateCard
import com.mlab.cutoff.service.CombinedState.Companion.rememberShizukuStateManager

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val shizukuManager = rememberShizukuStateManager()
    val shizukuState by shizukuManager.combinedState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .padding(16.dp)
    ) {
        CombinedStateCard(
            state = shizukuState,
            onInstallShizuku = { shizukuManager.installShizukuFromPlayStore() },
            onStartShizukuService = { shizukuManager.openShizuku() },
            onRequestPermission = { shizukuManager.requestPermission() },
            onOpenSettings = { }
        )
    }
}