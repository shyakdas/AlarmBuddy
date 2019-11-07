package com.quirkyalarm.services

import android.content.Context
import android.content.Intent
import android.support.v4.app.JobIntentService
import com.quirkyalarm.notification.NotificationActivity

class AlarmService : JobIntentService() {

    companion object {
        fun enqueueWork(context: Context?, intent: Intent) {
            if (context != null) {
                enqueueWork(context, AlarmService::class.java, 101, intent)
            }
        }
    }

    override fun onHandleWork(p0: Intent) {
        sendNotification()
    }

    private fun sendNotification() {
        val intent = Intent(this, NotificationActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
    }
}