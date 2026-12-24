package com.mlab.cutoff.presentation.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderDelete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mlab.cutoff.model.App
import com.mlab.cutoff.model.AppAction
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.glassShrink
import kotlin.math.roundToInt

private val MenuWidth = 248.dp
private val MenuCornerRadius = 28.dp
private val MenuMargin = 12.dp
private val MenuGap = 8.dp

// Without the glass blur (below Android 14), it has to be opaque to stay readable.
private val MenuAlpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) 0.5f else 1f

private val AppAction.label: String
    get() = when (this) {
        AppAction.Launch -> "Launch"
        AppAction.AppInfo -> "App info"
        AppAction.ClearCache -> "Clear cache"
        AppAction.ClearData -> "Clear data"
        AppAction.Remove -> "Remove from list"
        AppAction.Uninstall -> "Uninstall"
    }

private val AppAction.icon: ImageVector
    get() = when (this) {
        AppAction.Launch -> Icons.Rounded.RocketLaunch
        AppAction.AppInfo -> Icons.Rounded.Info
        AppAction.ClearCache -> Icons.Rounded.CleaningServices
        AppAction.ClearData -> Icons.Rounded.FolderDelete
        AppAction.Remove -> Icons.Rounded.RemoveCircle
        AppAction.Uninstall -> Icons.Rounded.Delete
    }

/** Can't be undone, so the menu asks first. */
private val AppAction.isDestructive get() = this == AppAction.ClearData || this == AppAction.Uninstall

/**
 * A liquid glass menu for [app] that pops up next to its card. It fills this scope, so that a tap
 * anywhere else closes it.
 *
 * @param anchor bounds of the card, in this scope.
 * @param onClosed called once the menu has shrunk away.
 */
@Composable
fun GlassScope.AppMenu(
    app: App,
    anchor: Rect,
    isEnabled: (AppAction) -> Boolean,
    onAction: (AppAction) -> Unit,
    onClosed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = rememberHaptics()
    var open by remember { mutableStateOf(true) }
    var confirming by remember { mutableStateOf<AppAction?>(null) }
    val progress = remember { Animatable(0f) }
    val currentOnClosed by rememberUpdatedState(onClosed)
    LaunchedEffect(open) {
        if (open) {
            progress.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
        } else {
            progress.animateTo(0f, tween(160))
            currentOnClosed()
        }
    }

    fun run(action: AppAction) {
        // Taps can still land while the menu shrinks away.
        if (!open) return
        if (action.isDestructive) haptics.confirm() else haptics.click()
        open = false
        onAction(action)
    }

    BackHandler { if (confirming != null) confirming = null else open = false }

    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind { drawRect(Color.Black, alpha = 0.25f * progress.value.coerceIn(0f, 1f)) }
                .clickable(interactionSource = null, indication = null, onClickLabel = "Close menu") { open = false }
        )
        Column(
            Modifier
                .nextTo(anchor, WindowInsets.safeDrawing)
                .glassShrink { progress.value }
                .width(MenuWidth)
                .glass(
                    cornerRadius = MenuCornerRadius,
                    tint = colors.surface.copy(alpha = MenuAlpha),
                    appearance = PanelGlass,
                )
                .semantics { paneTitle = "${app.name} options" }
                // Taps between the items shouldn't close the menu.
                .clickable(interactionSource = null, indication = null) {}
                .animateContentSize()
                .verticalScroll(rememberScrollState())
                .padding(8.dp)
        ) {
            val action = confirming
            if (action == null) {
                for (item in AppAction.entries) {
                    MenuItem(
                        action = item,
                        enabled = isEnabled(item),
                        onClick = {
                            if (item.isDestructive) {
                                haptics.click()
                                confirming = item
                            } else {
                                run(item)
                            }
                        },
                    )
                }
            } else {
                Confirmation(app, action, onCancel = { haptics.click(); confirming = null }, onConfirm = { run(action) })
            }
        }
    }
}

@Composable
private fun MenuItem(action: AppAction, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val color = (if (action.isDestructive) colors.error else colors.onSurface).copy(alpha = if (enabled) 1f else 0.38f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MenuCornerRadius - 8.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(action.icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Text(action.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun Confirmation(app: App, action: AppAction, onCancel: () -> Unit, onConfirm: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp)) {
        Text(
            text = "${action.label}?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
        )
        Text(
            text = when {
                action == AppAction.ClearData ->
                    "This deletes everything ${app.name} has stored on this phone, including accounts and settings."

                app.isSystem ->
                    "${app.name} is a system app. Your phone may not work properly without it, and getting it " +
                        "back can take a computer or a factory reset."

                else -> "This removes ${app.name} and its data from this phone."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
        )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onCancel, colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurface)) {
            Text("Cancel", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onConfirm, colors = ButtonDefaults.textButtonColors(contentColor = colors.error)) {
            Text(action.label, fontWeight = FontWeight.Bold)
        }
    }
}

/** Places this below [anchor], or above it when there's no room, inside [insets]. */
private fun Modifier.nextTo(anchor: Rect, insets: WindowInsets): Modifier = layout { measurable, constraints ->
    val margin = MenuMargin.roundToPx()
    val gap = MenuGap.roundToPx()
    val top = insets.getTop(this) + margin
    val bottom = constraints.maxHeight - insets.getBottom(this) - margin
    val left = insets.getLeft(this, layoutDirection) + margin
    val right = constraints.maxWidth - insets.getRight(this, layoutDirection) - margin
    val placeable = measurable.measure(
        constraints.copy(
            minWidth = 0,
            minHeight = 0,
            maxWidth = (right - left).coerceAtLeast(0),
            maxHeight = (bottom - top).coerceAtLeast(0),
        )
    )
    val below = anchor.bottom.roundToInt() + gap
    val above = anchor.top.roundToInt() - gap - placeable.height
    val y = when {
        below + placeable.height <= bottom -> below
        above >= top -> above
        else -> bottom - placeable.height
    }
    val x = anchor.center.x.roundToInt() - placeable.width / 2
    layout(constraints.maxWidth, constraints.maxHeight) {
        placeable.place(
            x.coerceIn(left, (right - placeable.width).coerceAtLeast(left)),
            y.coerceIn(top, (bottom - placeable.height).coerceAtLeast(top)),
        )
    }
}
