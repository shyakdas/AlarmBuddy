package com.quirkyalarm

import android.app.Application
import android.content.Context
import com.amplitude.api.Amplitude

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
        Amplitude.getInstance().initialize(this, "62b810093be6d04cf61742c71676d204")
            .enableForegroundTracking(
                Application()
            )
    }
}