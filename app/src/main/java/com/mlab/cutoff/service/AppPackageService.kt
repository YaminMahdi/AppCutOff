package com.mlab.cutoff.service

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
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
            packageManager.getInstalledPackages(0)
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
                            isSystem = applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0,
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

    /** Opens the system's App info page. */
    fun openAppInfo(context: Context, packageName: String) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            )
        } catch (e: ActivityNotFoundException) {
            e.printStackTrace()
        }
    }

    /** Whether the app has a screen to open. Also finds the ones of disabled apps. */
    fun canLaunch(context: Context, packageName: String): Boolean {
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName)
        return context.packageManager
            .queryIntentActivities(launcher, PackageManager.MATCH_DISABLED_COMPONENTS)
            .isNotEmpty()
    }

    /** Opens the app, which has to be enabled. */
    fun launch(context: Context, packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    enum class ClearCacheResult { Cleared, Failed, Unsupported }

    /**
     * Before Android 13, `pm clear` ignores `--cache-only` and deletes all of the app's data, so
     * this only runs where the option is known to exist.
     */
    suspend fun App.clearCache(): ClearCacheResult = withContext(Dispatchers.IO) {
        val exitCode = AdbService.runCommand(
            "pm help | grep -q -e --cache-only || exit $NO_CACHE_ONLY; pm clear --user 0 --cache-only $packageName"
        )
        when (exitCode) {
            0 -> ClearCacheResult.Cleared
            NO_CACHE_ONLY -> ClearCacheResult.Unsupported
            else -> ClearCacheResult.Failed
        }
    }

    suspend fun App.clearData(): Boolean = withContext(Dispatchers.IO) {
        AdbService.executeAdbCommand("pm clear --user 0 $packageName")
    }

    suspend fun App.uninstall(): Boolean = withContext(Dispatchers.IO) {
        AdbService.executeAdbCommand("pm uninstall --user 0 $packageName")
    }

    private const val NO_CACHE_ONLY = 64
}
