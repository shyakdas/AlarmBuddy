package com.quirkyalarm

import android.app.Application
import android.content.Context
import com.quirkyalarm.utils.BuildUtils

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
            //     Analytics.init(this)
            //        Fabric.with(this, Crashlytics())
        }
    }
}