package com.mlab.cutoff.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mlab.cutoff.model.App
import com.mlab.cutoff.presentation.components.AppToggleItem
import com.mlab.cutoff.presentation.components.CombinedStateCard
import com.mlab.cutoff.service.CombinedState
import com.mlab.cutoff.service.ShizukuService

@Composable
fun HomeScreen(
    shizukuManager: ShizukuService,
    shizukuState: CombinedState,
    preselectedApps: List<App>,
    allApps: List<App>,
    onAddClick : () -> Unit,
    onAddPreSelectedClick : (List<App>) -> Unit,
    onToggleAppState : (App, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onAddClick()
                    showBottomSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Rounded.Add, "Select Apps")
            }
        },
        modifier = modifier
            .padding(16.dp)
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues)
        ) {
            CombinedStateCard(
                state = shizukuState,
                onInstallShizuku = { shizukuManager.installShizukuFromPlayStore() },
                onStartShizukuService = { shizukuManager.openShizuku() },
                onRequestPermission = { shizukuManager.requestPermission() },
                onOpenSettings = { }
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 16.dp)
            ) {
                items(preselectedApps) {
                    AppToggleItem(
                        app = it,
                        isEnabled = it.isEnabled,
                        onToggle = { enabled ->
                            onToggleAppState(it, enabled)
                        }
                    )
                }
            }
        }
        if (showBottomSheet) {
            AppSelectionBottomSheet(
                preselectedApps = preselectedApps,
                allApps = allApps,
                onDismiss = { showBottomSheet = false },
                onSave = { selectedApps ->
                    showBottomSheet = false
                    onAddPreSelectedClick(selectedApps)
                }
            )
        }
    }

}