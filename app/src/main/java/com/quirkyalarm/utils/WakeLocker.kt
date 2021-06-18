package com.quirkyalarm.utils

import android.content.Context
import android.os.PowerManager
import com.quirkyalarm.screens.notification.activity.NotificationActivity


abstract class WakeLocker {

    companion object {
        private var wakeLocker: PowerManager.WakeLock? = null

        fun acquire(context: Context?) {
            val pm = context?.getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLocker = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK or
                        PowerManager.ACQUIRE_CAUSES_WAKEUP or
                        PowerManager.ON_AFTER_RELEASE, NotificationActivity.TAG
            )
            wakeLocker?.acquire(10 * 60 * 1000L /*10 minutes*/)
        }

        fun release() {
            if (wakeLocker != null && wakeLocker?.isHeld as Boolean) {
                wakeLocker?.release()
            }
        }
    }
}