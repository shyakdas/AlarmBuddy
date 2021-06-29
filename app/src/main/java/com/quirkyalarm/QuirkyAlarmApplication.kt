package com.quirkyalarm

import android.app.Application
import android.content.Context
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.BuildUtils
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QuirkyAlarmApplication : Application() {

    init {
        instance = this
    }

    companion object {
        private var instance: QuirkyAlarmApplication? = null

        fun applicationContext(): Context {
            return instance!!.applicationContext
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (BuildUtils.isReleaseBuild()) {
            Analytics.init(this)
        }
    }
}