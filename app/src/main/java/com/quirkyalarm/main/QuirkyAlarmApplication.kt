package com.quirkyalarm.main

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QuirkyAlarmApplication : Application() {

    override fun onCreate() {
        super.onCreate()
    }
}