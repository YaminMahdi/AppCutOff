package com.mlab.cutoff.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.mlab.cutoff.model.App

/** @param onClick gets the bounds of the card in the window's root, to open a menu next to it. */
@Composable
fun AppToggleItem(
    app: App,
    onClick: (bounds: Rect) -> Unit,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val coordinates = remember { arrayOfNulls<LayoutCoordinates>(1) }
    FrostedCard(
        modifier
            .onGloballyPositioned { coordinates[0] = it }
            .clip(CardShape)
            .clickable(onClickLabel = "Show options") {
                haptics.click()
                coordinates[0]?.takeIf { it.isAttached }?.let { onClick(it.boundsInRoot()) }
            }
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
