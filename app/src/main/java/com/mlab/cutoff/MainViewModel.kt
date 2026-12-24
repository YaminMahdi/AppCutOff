package com.mlab.cutoff

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mlab.cutoff.model.App
import com.mlab.cutoff.model.AppAction
import com.mlab.cutoff.model.AppList
import com.mlab.cutoff.service.AppPackageService
import com.mlab.cutoff.service.AppPackageService.ClearCacheResult
import com.mlab.cutoff.service.AppPackageService.clearCache
import com.mlab.cutoff.service.AppPackageService.clearData
import com.mlab.cutoff.service.AppPackageService.disableApp
import com.mlab.cutoff.service.AppPackageService.enableApp
import com.mlab.cutoff.service.AppPackageService.uninstall
import com.mlab.cutoff.service.CombinedState
import com.mlab.cutoff.utils.PrefKeys
import com.mlab.cutoff.utils.datastore
import com.mlab.cutoff.utils.mapAsync
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _installedApps = MutableStateFlow<List<App>>(listOf())
    private var loadAppsJob: Job? = null
    val installedApps = _installedApps.asStateFlow()

    /** Short messages for the user. */
    val infoFlow = MutableSharedFlow<String>()

    val preSelectedApps = datastore.readAsFlow(PrefKeys.APPS, AppList())
        .map { it.list }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = listOf()
        )

    /** Replaces the saved list, so apps missing from [apps] are removed from it. */
    fun setPreSelected(apps: List<App>) {
        viewModelScope.launch {
            datastore.saveAsync(
                key = PrefKeys.APPS,
                value = AppList(apps.sortedBy { it.name.lowercase() })
            )
        }
    }

    fun updatePreSelected(apps: List<App>) {
        if (apps.isEmpty() || preSelectedApps.value == apps) return
        viewModelScope.launch {
            datastore.saveAsync(
                key = PrefKeys.APPS,
                value = AppList(apps)
            )
        }
    }

    /** Rereads the saved apps, which may have been changed or uninstalled outside this app. */
    fun refreshPreSelected(context: Context) {
        val saved = preSelectedApps.value
        if (saved.isEmpty()) return
        viewModelScope.launch {
            val current = saved.mapAsync {
                AppPackageService.getDetailsForPackage(context, it.packageName)
            }.filterNotNull()
            // Skip if the list was changed here in the meantime.
            if (current != saved && preSelectedApps.value == saved) setPreSelected(current)
        }
    }

    fun getInstalledApps(context: Context) {
        loadAppsJob?.cancel()
        _installedApps.value = listOf()
        loadAppsJob = viewModelScope.launch {
            _installedApps.value =
                AppPackageService.getInstalledPackages(context).mapAsync { packageName ->
                    AppPackageService.getDetailsForPackage(context, packageName)
                }.filterNotNull().sortedBy { it.name.lowercase() }
        }
    }

    fun enableApp(app: App, state: CombinedState) {
        viewModelScope.launch {
            if (state.isReady && app.enableApp()) setEnabled(app, true)
            else infoFlow.emit("Couldn't unfreeze ${app.name}")
        }
    }

    fun disableApp(app: App, state: CombinedState) {
        viewModelScope.launch {
            if (state.isReady && app.disableApp()) setEnabled(app, false)
            else infoFlow.emit("Couldn't freeze ${app.name}")
        }
    }

    private fun setEnabled(app: App, enabled: Boolean) = updatePreSelected(
        preSelectedApps.value.map {
            if (it.packageName == app.packageName) it.copy(isEnabled = enabled) else it
        }
    )

    /** Runs a choice from an app's menu, and reports how it went in [infoFlow]. */
    fun runAction(context: Context, app: App, action: AppAction) {
        viewModelScope.launch {
            when (action) {
                AppAction.Launch -> {
                    if (!app.isEnabled) {
                        if (!app.enableApp()) {
                            infoFlow.emit("Couldn't unfreeze ${app.name}")
                            return@launch
                        }
                        setEnabled(app, true)
                    }
                    if (!AppPackageService.launch(context, app.packageName)) {
                        infoFlow.emit("Couldn't open ${app.name}")
                    }
                }

                AppAction.AppInfo -> AppPackageService.openAppInfo(context, app.packageName)

                AppAction.ClearCache -> when (app.clearCache()) {
                    ClearCacheResult.Cleared -> infoFlow.emit("Cleared ${app.name}'s cache")
                    ClearCacheResult.Failed -> infoFlow.emit("Couldn't clear ${app.name}'s cache")
                    ClearCacheResult.Unsupported -> {
                        infoFlow.emit("Clear the cache under Storage on this Android version")
                        AppPackageService.openAppInfo(context, app.packageName)
                    }
                }

                AppAction.ClearData -> infoFlow.emit(
                    if (app.clearData()) "Cleared ${app.name}'s data" else "Couldn't clear ${app.name}'s data"
                )

                AppAction.Uninstall -> if (app.uninstall()) {
                    setPreSelected(preSelectedApps.value.filter { it.packageName != app.packageName })
                    infoFlow.emit("Uninstalled ${app.name}")
                } else {
                    infoFlow.emit("Couldn't uninstall ${app.name}")
                }
            }
        }
    }
}
