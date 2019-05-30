package com.quirkyalarm

import android.app.Application
import android.content.Context

class QuirkyAlarm : Application() {

    init {
        instance = this
    }

    companion object {
        private var instance: QuirkyAlarm? = null

        fun applicationContext(): Context {
            return instance!!.applicationContext
        }
    }

    override fun onCreate() {
        super.onCreate()
    }
}