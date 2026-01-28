package com.mlab.cutoff

import android.app.Application
import com.mlab.cutoff.utils.SharedPreferenceUtils

class CutOffApplication: Application() {

    val preference by lazy {
        SharedPreferenceUtils(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: CutOffApplication
    }
}