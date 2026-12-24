package com.mlab.cutoff.presentation.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mlab.cutoff.model.App
import com.mlab.cutoff.presentation.components.AppSelectionItem
import com.mlab.cutoff.presentation.components.ButtonBlur
import com.mlab.cutoff.presentation.components.GlassBackground
import com.mlab.cutoff.presentation.components.GlassPillButton
import com.mlab.cutoff.presentation.components.GlassSheetEdge
import com.mlab.cutoff.presentation.components.PanelGlass
import com.mlab.cutoff.presentation.components.clearGlassTint
import com.mlab.cutoff.presentation.components.prominentGlassTint
import com.mlab.cutoff.presentation.components.rememberHaptics
import dev.supergooey.materialglass.components.GlassButtonGroup
import dev.supergooey.materialglass.components.GlassButtonGroupColors
import dev.supergooey.materialglass.components.GlassButtonGroupDefaults
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.glass.GlassScope

// Without blur behind it (below Android 12), the sheet has to be more opaque to stay readable.
private val SheetAlpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.7f else 0.97f

private val SheetCornerRadius = 32.dp
private val SearchHeight = 56.dp
private val SearchGap = 12.dp

// The list scrolls under the tabs and ends behind the middle of the search bar, where the
// pill is widest and hides the cut.
private val ListTop = SearchGap + SearchHeight / 2
private val ControlsHeight = SearchGap + SearchHeight + SearchGap + GlassButtonSize.Small.height

private val AppTabs = listOf("User", "System")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSelectionBottomSheet(
    preselectedApps: List<App>,
    allApps: List<App>,
    onDismiss: () -> Unit,
    onSave: (selectedApps: List<App>) -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = modifier,
        shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
        containerColor = Color.Transparent,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.2f),
        dragHandle = null,
        // The backdrop runs behind the navigation bar; the content pads itself.
        contentWindowInsets = { WindowInsets(0) },
    ) {
        AppSelectionContent(
            preselectedApps = preselectedApps,
            allApps = allApps,
            onDismiss = onDismiss,
            onSave = onSave,
            modifier = Modifier.fillMaxHeight(0.92f),
        )
    }
}

@Composable
fun AppSelectionContent(
    preselectedApps: List<App>,
    allApps: List<App>,
    onDismiss: () -> Unit,
    onSave: (selectedApps: List<App>) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    // Shared by both tabs, so switching or searching never drops a selection.
    var selectedApps by remember {
        mutableStateOf(preselectedApps.map { it.packageName }.toSet())
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val appsByTab = remember(allApps, searchQuery) {
        val query = searchQuery.trim()
        val matching = allApps.filter {
            it.name.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
        }
        val (system, user) = matching.partition { it.isSystem }
        listOf(user, system)
    }
    val listStates = List(AppTabs.size) { rememberLazyListState() }

    GlassScope(modifier.fillMaxWidth()) {
        GlassBackground(Modifier.fillMaxSize(), baseAlpha = SheetAlpha)
        GlassSheetEdge(SheetCornerRadius)

        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 8.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Select apps",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${selectedApps.size} selected",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    enabled = selectedApps.isNotEmpty(),
                    onClick = {
                        haptics.click()
                        selectedApps = emptySet()
                    },
                ) {
                    Text("Clear all")
                }
            }

            val apps = appsByTab[selectedTab]
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .imePadding()
            ) {
                when {
                    allApps.isEmpty() -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                    apps.isEmpty() -> Text(
                        text = "No ${AppTabs[selectedTab].lowercase()} apps found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    else -> LazyColumn(
                        state = listStates[selectedTab],
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = ListTop),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = ControlsHeight - ListTop + 12.dp,
                            bottom = 128.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(apps, key = { it.packageName }) { app ->
                            AppSelectionItem(
                                app = app,
                                isSelected = app.packageName in selectedApps,
                                onToggle = { selected ->
                                    haptics.toggle(selected)
                                    selectedApps =
                                        if (selected) selectedApps + app.packageName
                                        else selectedApps - app.packageName
                                },
                            )
                        }
                    }
                }

                // After the list, so the controls floating over it get the touches.
                Column {
                    GlassSearchField(
                        query = searchQuery,
                        onQueryChange = { query ->
                            searchQuery = query
                            // The lists would otherwise stay on the app that was at the top.
                            listStates.forEach { it.requestScrollToItem(0) }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = SearchGap),
                    )

                    GlassButtonGroup(
                        checked = AppTabs.indices.map { it == selectedTab },
                        onCheckedChange = { index, _ ->
                            if (index != selectedTab) haptics.tick()
                            selectedTab = index
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        size = GlassButtonSize.Small,
                        role = Role.RadioButton,
                        // The same glass as the Cancel and Save buttons.
                        colors = GlassButtonGroupColors(
                            containerColor = clearGlassTint(),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            checkedContainerColor = prominentGlassTint(),
                            checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        tintAlpha = 1f,
                        appearance = GlassButtonGroupDefaults.appearance(GlassButtonSize.Small).copy(extrusion = 5.dp, blurRadius = ButtonBlur),
                    ) { index ->
                        Text(
                            if (allApps.isEmpty()) AppTabs[index] else "${AppTabs[index]} (${appsByTab[index].size})",
                                fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassPillButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        prominent = false,
                        modifier = Modifier.weight(1f),
                    )
                    GlassPillButton(
                        text = "Save",
                        // Saving replaces the list, so wait until the apps have loaded.
                        enabled = allApps.isNotEmpty(),
                        onClick = { onSave(allApps.filter { it.packageName in selectedApps }) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassScope.GlassSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        modifier = modifier
            .fillMaxWidth()
            .height(SearchHeight)
            .glass(cornerRadius = 28.dp, tint = colors.surface.copy(alpha = 0.5f), appearance = PanelGlass),
        decorationBox = { textField ->
            Row(
                modifier = Modifier.padding(start = 20.dp, end = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.onSurfaceVariant)
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("Search apps", style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
                    }
                    textField()
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = colors.onSurfaceVariant)
                    }
                }
            }
        },
    )
}
