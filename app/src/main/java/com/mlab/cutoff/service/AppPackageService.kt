package com.mlab.cutoff.service

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import com.mlab.cutoff.model.App
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppPackageService {

    suspend fun getInstalledPackages(
        context: Context, packageInfoFilter: (PackageInfo) -> Boolean = { true }
    ): List<String> {
        val packageManager = context.packageManager

        return withContext(Dispatchers.Default) {
            packageManager.getInstalledPackages(PackageManager.GET_META_DATA)
                .filter(packageInfoFilter).map(PackageInfo::packageName)
        }
    }

    suspend fun getIconForPackage(context: Context, packageName: String): ImageBitmap? {
        val packageManager = context.packageManager
        return withContext(Dispatchers.IO) {
            try {
                packageManager.getPackageInfo(packageName, 0)
                    ?.applicationInfo
                    ?.loadIcon(packageManager)
                    ?.toBitmap()?.asImageBitmap()
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    @Composable
    fun rememberIconForPackage(packageName: String): ImageBitmap? {
        val context = LocalContext.current
        val packageManager = context.packageManager
        return remember {
            try {
                packageManager.getPackageInfo(packageName, 0)
                    ?.applicationInfo
                    ?.loadIcon(packageManager)
                    ?.toBitmap()?.asImageBitmap()
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    suspend fun getDetailsForPackage(context: Context, packageName: String): App? {
        val packageManager = context.packageManager

        return withContext(Dispatchers.Default) {
            try {
                packageManager.getPackageInfo(packageName, 0)?.let { packageInfo ->
                    packageInfo.applicationInfo?.let { applicationInfo ->
                        App(
                            name = applicationInfo.loadLabel(packageManager).toString(),
                            packageName = packageInfo.packageName,
                            isEnabled = applicationInfo.enabled,
                        )
                    }
                }
            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
                null
            }
        }
    }

    suspend fun App.enableApp(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                AdbService.executeAdbCommand("pm enable $packageName")
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    suspend fun App.disableApp(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                AdbService.executeAdbCommand("pm disable-user --user 0 $packageName")
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    suspend fun App.startApp(context: Context) {
        if (!isEnabled)
            enableApp()
        try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
                ?.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            context.startActivity(launchIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}