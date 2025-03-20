package com.quirkyalarm.main

import android.app.Application
import com.quirkyalarm.BuildConfig
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QuirkyAlarmApplication : Application() {

    override fun onCreate() {
        super.onCreate()
//        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(isFirebaseEnabled())
//        if (isFirebaseEnabled()) {
//            firebaseAnalytics = Firebase.analytics
//        }
    }

    companion object {

//        private var firebaseAnalytics: FirebaseAnalytics? = null

        fun isFirebaseEnabled(): Boolean {
            return !BuildConfig.DEBUG
        }
    }
}