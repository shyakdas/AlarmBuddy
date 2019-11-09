package com.quirkyalarm.services

import android.content.Context
import android.content.Intent
import android.support.v4.app.JobIntentService
import com.quirkyalarm.notification.NotificationActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY

class AlarmService : JobIntentService() {

    companion object {
        fun enqueueWork(context: Context?, p0: Intent) {
            if (context != null) {
                enqueueWork(context, AlarmService::class.java, 101, p0)
            }
        }
    }

    override fun onHandleWork(p0: Intent) {
        sendNotification(p0)
    }

    private fun sendNotification(dataIntent: Intent) {
        val alarmModel = dataIntent.getStringExtra(ALARM_KEY)
        val intent = Intent(this, NotificationActivity::class.java)
        intent.putExtra(ALARM_KEY, alarmModel)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
    }
}