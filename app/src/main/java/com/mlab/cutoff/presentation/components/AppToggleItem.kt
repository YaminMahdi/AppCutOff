package com.mlab.cutoff.presentation.components

import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.mlab.cutoff.model.App

@Composable
fun AppToggleItem(
    app: App,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    FrostedCard(modifier) {
        AppInfoRow(app, dimmed = !app.isEnabled) {
            Switch(
                checked = app.isEnabled,
                onCheckedChange = onToggle,
                modifier = Modifier.semantics { contentDescription = app.name }
            )
        }
    }
}
