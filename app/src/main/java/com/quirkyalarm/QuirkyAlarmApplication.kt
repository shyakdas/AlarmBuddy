package com.quirkyalarm

import android.app.Application
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QuirkyAlarmApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(isFirebaseEnabled())
        if (isFirebaseEnabled()) {
            firebaseAnalytics = Firebase.analytics
        }
    }

    companion object {

        private var firebaseAnalytics: FirebaseAnalytics? = null

        fun isFirebaseEnabled(): Boolean {
            return !BuildConfig.DEBUG
        }
    }
}