package com.quirkyalarm

import android.app.Application
import android.util.Log
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QuirkyAlarmApplication : Application(), LifecycleObserver {

    override fun onCreate() {
        super.onCreate()
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(isFirebaseEnabled())
        if (isFirebaseEnabled()) {
            initFirebaseRemoteConfig()
            firebaseAnalytics = Firebase.analytics
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    private fun initFirebaseRemoteConfig() {
        FirebaseApp.initializeApp(this)
        FirebaseRemoteConfig.getInstance().apply {
            //set this during development
            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(0)
                .build()
            setConfigSettingsAsync(configSettings)
            //set this during development

            setDefaultsAsync(R.xml.remote_config_defaults)
            fetchAndActivate().addOnCompleteListener { task ->
                val updated = task.result
                if (task.isSuccessful) {
                    val updated = task.result
                    Log.d("QuirkyAlarmApplication", "Config params updated: $updated")
                } else {
                    Log.d("QuirkyAlarmApplication", "Config params updated: $updated")
                }
            }.addOnFailureListener {
                Log.d("QuirkyAlarmApplication", "Failed to fetch")
            }
        }
    }

    companion object {

        private var firebaseAnalytics: FirebaseAnalytics? = null

        fun isFirebaseEnabled(): Boolean {
            return !BuildConfig.DEBUG
        }
    }
}