package com.mlab.cutoff

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mlab.cutoff.model.App
import com.mlab.cutoff.service.AppPackageService
import com.mlab.cutoff.service.AppPackageService.disableApp
import com.mlab.cutoff.service.AppPackageService.enableApp
import com.mlab.cutoff.service.CombinedState
import com.mlab.cutoff.utils.PrefKeys
import com.mlab.cutoff.utils.mapAsync
import com.mlab.cutoff.utils.pref
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _installedApps = MutableStateFlow<List<App>>(listOf())
    val installedApps = _installedApps.asStateFlow()

    private val _preSelectedApps = MutableStateFlow<List<App>>(listOf())
    val preSelectedApps = _preSelectedApps.asStateFlow()

    init {
        viewModelScope.launch {
            _preSelectedApps.value = pref.read(PrefKeys.APPS, listOf<App>())
        }
    }


    fun getInstalledApps(context: Context) {
        _installedApps.value = listOf()
        viewModelScope.launch {
            _installedApps.value = AppPackageService.getInstalledPackages(context).mapAsync { packageName ->
                AppPackageService.getDetailsForPackage(context, packageName)?.also {
                    _installedApps.value += it
                    it.cacheIcon(context)
                }
            }.filterNotNull()
        }
    }

    fun enableApp(app: App, state: CombinedState) {
        if (!state.isReady)
            return
        viewModelScope.launch {
            app.enableApp()
        }
    }

    fun disableApp(app: App, state: CombinedState) {
        if (!state.isReady)
            return
        viewModelScope.launch {
            app.disableApp()
        }
    }



}