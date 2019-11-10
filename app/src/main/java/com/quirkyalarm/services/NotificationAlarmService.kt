package com.quirkyalarm.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.support.v4.app.JobIntentService
import android.support.v4.app.NotificationCompat
import com.quirkyalarm.R
import com.quirkyalarm.notification.NotificationActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY

class NotificationAlarmService : JobIntentService() {

    companion object {
        fun enqueueWork(context: Context?, intent: Intent) {
            if (context != null) {
                enqueueWork(context, NotificationAlarmService::class.java, 101, intent)
            }
        }
    }

    override fun onHandleWork(p0: Intent) {
        sendNotification(p0)
    }

    private fun sendNotification(dataIntent: Intent) {
        val alarmModel = dataIntent.getStringExtra(ALARM_KEY)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "quirky_alarm_id"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = "Quirky Alarm"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val notificationChannel = NotificationChannel(channelId, channelName, importance)
            manager.createNotificationChannel(notificationChannel)
        }

        val builder = NotificationCompat.Builder(this, channelId)
        builder.setDefaults(Notification.DEFAULT_ALL)
        builder.setOngoing(true)
        builder.setWhen(System.currentTimeMillis())
        builder.priority = Notification.PRIORITY_HIGH
        builder.setSmallIcon(android.R.drawable.btn_star)
        builder.setContentTitle("This is title of notification")
        builder.setContentText("This is a notification Text")
        builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
        val intent = Intent(this, NotificationActivity::class.java)
        intent.putExtra(ALARM_KEY, alarmModel)
        val pendingIntent =
            PendingIntent.getActivity(this, 113, intent, PendingIntent.FLAG_UPDATE_CURRENT)
        builder.setContentIntent(pendingIntent)
        builder.setAutoCancel(true)
        manager.notify(115, builder.build())
    }
}