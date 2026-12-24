package com.mlab.cutoff.presentation.components

import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mlab.cutoff.model.App

@Composable
fun AppSelectionItem(
    app: App,
    isSelected: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    FrostedCard(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .toggleable(value = isSelected, role = Role.Checkbox, onValueChange = onToggle),
        selected = isSelected,
    ) {
        AppInfoRow(app) {
            Checkbox(checked = isSelected, onCheckedChange = null)
        }
    }
}
