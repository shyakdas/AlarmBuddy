package com.quirkyalarm

import android.app.Application
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.ktx.Firebase
import com.quirkyalarm.utils.QuirkyAlarmExoPlayer
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QuirkyAlarmApplication : Application(), LifecycleObserver {

    override fun onCreate() {
        super.onCreate()
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(isFirebaseEnabled())
        if (isFirebaseEnabled()) {
            firebaseAnalytics = Firebase.analytics
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    private fun onAppBackgrounded() {
        QuirkyAlarmExoPlayer.releasePlayer()
    }

    companion object {

        private var firebaseAnalytics: FirebaseAnalytics? = null

        fun isFirebaseEnabled(): Boolean {
            return !BuildConfig.DEBUG
        }
    }
}