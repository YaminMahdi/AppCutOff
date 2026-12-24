package com.mlab.cutoff

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mlab.cutoff.model.App
import com.mlab.cutoff.model.AppList
import com.mlab.cutoff.service.AppPackageService
import com.mlab.cutoff.service.AppPackageService.disableApp
import com.mlab.cutoff.service.AppPackageService.enableApp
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
            if (!state.isReady) {
                infoFlow.emit("Failed to enable app")
                return@launch
            }
            if (app.enableApp()) {
                updatePreSelected(
                    preSelectedApps.value.mapAsync {
                        if (it.packageName == app.packageName) {
                            it.copy(isEnabled = true)
                        } else it
                    }
                )
            }
        }
    }

    fun disableApp(app: App, state: CombinedState) {
        viewModelScope.launch {
            if (!state.isReady) {
                infoFlow.emit("Failed to disable app")
                return@launch
            }
            if (app.disableApp()) {
                updatePreSelected(
                    preSelectedApps.value.mapAsync {
                        if (it.packageName == app.packageName) {
                            it.copy(isEnabled = false)
                        } else it
                    }
                )
            }
        }
    }
}