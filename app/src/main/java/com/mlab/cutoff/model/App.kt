package com.mlab.cutoff.model

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import com.mlab.cutoff.service.AppPackageService


data class App(
    val name: String,
    val packageName: String,
    val isEnabled: Boolean
) {
    val icon: ImageBitmap?
        get() = _cachedIcons[packageName]

    suspend fun cacheIcon(context: Context): ImageBitmap? {
        return _cachedIcons[packageName] ?: AppPackageService.getIconForPackage(
            context,
            packageName
        )?.apply {
            _cachedIcons[packageName] = this
        }
    }

    companion object {
        private val _cachedIcons = mutableMapOf<String, ImageBitmap>()
    }
}