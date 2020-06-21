package com.quirkyalarm.services

import android.content.Context
import android.content.Intent
import androidx.core.app.JobIntentService
import com.quirkyalarm.activity.notification.NotificationActivity
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_SERVICE_JOB_ID
import com.quirkyalarm.utils.QuirkyAlarmEvent

class AlarmService : JobIntentService() {

    companion object {
        fun enqueueWork(context: Context?, p0: Intent) {
            Analytics.event(QuirkyAlarmEvent.ALARM_SERVICE_CALLED)
                .prop(QuirkyAlarmEvent.INFORMATION, QuirkyAlarmEvent.INFORMATION).logEvent()
            if (context != null) {
                enqueueWork(context, AlarmService::class.java, ALARM_SERVICE_JOB_ID, p0)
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