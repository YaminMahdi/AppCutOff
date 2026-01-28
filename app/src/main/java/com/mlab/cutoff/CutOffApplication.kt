package com.mlab.cutoff

import android.app.Application
import com.mlab.cutoff.utils.DataStoreUtils

class CutOffApplication: Application() {
    val datastore by lazy {
        DataStoreUtils(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: CutOffApplication
    }
}