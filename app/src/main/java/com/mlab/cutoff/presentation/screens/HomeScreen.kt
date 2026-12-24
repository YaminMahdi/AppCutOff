package com.mlab.cutoff.presentation.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mlab.cutoff.model.App
import com.mlab.cutoff.presentation.components.AppToggleItem
import com.mlab.cutoff.presentation.components.CombinedStateCard
import com.mlab.cutoff.presentation.components.GlassBackground
import com.mlab.cutoff.presentation.components.GlassPillButton
import com.mlab.cutoff.service.AppPackageService
import com.mlab.cutoff.service.CombinedState
import com.mlab.cutoff.service.ShizukuService
import dev.supergooey.materialglass.glass.GlassScope

@Composable
fun HomeScreen(
    shizukuManager: ShizukuService,
    shizukuState: CombinedState,
    preselectedApps: List<App>,
    allApps: List<App>,
    onAddClick: () -> Unit,
    onSaveSelection: (List<App>) -> Unit,
    onToggleAppState: (App, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showBottomSheet by remember { mutableStateOf(false) }
    val blurRadius by animateDpAsState(if (showBottomSheet) 16.dp else 0.dp, label = "blur")

    HomeContent(
        state = shizukuState,
        apps = preselectedApps,
        onInstallShizuku = shizukuManager::installShizukuFromPlayStore,
        onStartShizukuService = shizukuManager::openShizuku,
        onRequestPermission = { shizukuManager.requestPermission() },
        onAddClick = {
            onAddClick()
            showBottomSheet = true
        },
        onAppClick = { AppPackageService.openAppInfo(context, it.packageName) },
        onToggleAppState = onToggleAppState,
        // Frosts the screen behind the translucent sheet (no effect below Android 12).
        modifier = modifier.blur(blurRadius),
    )

    if (showBottomSheet) {
        AppSelectionBottomSheet(
            preselectedApps = preselectedApps,
            allApps = allApps,
            onDismiss = { showBottomSheet = false },
            onSave = { selectedApps ->
                showBottomSheet = false
                onSaveSelection(selectedApps)
            }
        )
    }
}

@Composable
fun HomeContent(
    state: CombinedState,
    apps: List<App>,
    onInstallShizuku: () -> Unit,
    onStartShizukuService: () -> Unit,
    onRequestPermission: () -> Unit,
    onAddClick: () -> Unit,
    onAppClick: (App) -> Unit,
    onToggleAppState: (App, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    // The list scrolls under the glass header, so it starts below the header's measured height.
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeight = with(LocalDensity.current) { headerHeightPx.toDp() }

    GlassScope(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            GlassBackground(Modifier.fillMaxSize())

            if (apps.isEmpty()) {
                EmptyState(Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = headerHeight + 4.dp,
                        bottom = 128.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        AppToggleItem(
                            app = app,
                            onClick = { onAppClick(app) },
                            onToggle = { onToggleAppState(app, it) },
                        )
                    }
                }
            }

            CombinedStateCard(
                state = state,
                onInstallShizuku = onInstallShizuku,
                onStartShizukuService = onStartShizukuService,
                onRequestPermission = onRequestPermission,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .onSizeChanged { headerHeightPx = it.height }
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            GlassPillButton(
                text = "Add apps",
                icon = Icons.Rounded.Add,
                onClick = onAddClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(24.dp),
            )
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Icons.Rounded.Apps,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp),
        )
        Text(
            "No apps yet",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            "Add the apps you want to switch on and off.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
