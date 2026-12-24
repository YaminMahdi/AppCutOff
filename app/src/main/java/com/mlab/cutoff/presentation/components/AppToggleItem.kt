package com.mlab.cutoff.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.mlab.cutoff.model.App

@Composable
fun AppToggleItem(
    app: App,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    FrostedCard(
        modifier
            .clip(CardShape)
            .clickable(onClickLabel = "Open app info", onClick = onClick)
    ) {
        Box(Modifier.frost(frozen = !app.isEnabled, cornerRadius = CardCornerRadius)) {
            AppInfoRow(app, dimmed = !app.isEnabled) {
                GlassSwitch(
                    checked = app.isEnabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.semantics { contentDescription = app.name }
                )
            }
        }
    }
}
