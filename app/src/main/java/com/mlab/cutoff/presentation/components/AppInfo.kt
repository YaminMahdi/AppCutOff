package com.mlab.cutoff.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mlab.cutoff.model.App
import com.mlab.cutoff.service.AppPackageService

/** Icon, name and package of an app, followed by a trailing control. */
@Composable
fun AppInfoRow(
    app: App,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
    trailing: @Composable RowScope.() -> Unit,
) {
    val contentColor = LocalContentColor.current.let { if (dimmed) it.copy(alpha = 0.8f) else it }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(app.packageName, alpha = if (dimmed) 0.6f else 1f)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp)
        ) {
            Text(
                text = app.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = contentColor.alpha * 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!app.isEnabled) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.AcUnit,
                        contentDescription = null,
                        tint = frozenColor(),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Frozen",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = frozenColor(),
                    )
                }
            }
        }
        trailing()
    }
}

@Composable
private fun AppIcon(packageName: String, alpha: Float) {
    val context = LocalContext.current
    // Loaded off the main thread, so long lists scroll smoothly.
    val icon by produceState<ImageBitmap?>(null, packageName) {
        value = AppPackageService.getIconForPackage(context, packageName)
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        icon?.let {
            Image(bitmap = it, contentDescription = null, modifier = Modifier.size(48.dp), alpha = alpha)
        } ?: Icon(
            Icons.Rounded.Android,
            contentDescription = null,
            tint = LocalContentColor.current.copy(alpha = 0.3f),
            modifier = Modifier.size(32.dp),
        )
    }
}
