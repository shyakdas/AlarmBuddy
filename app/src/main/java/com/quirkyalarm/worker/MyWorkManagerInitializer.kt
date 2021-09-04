package com.quirkyalarm.worker

import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager

class MyWorkManagerInitializer : MyContentProvider() {

    override fun onCreate(): Boolean {
        WorkManager.initialize(
            context!!,
            Configuration.Builder()
                .setMinimumLoggingLevel(Log.DEBUG)
                .build()
        )
        return true
    }
}