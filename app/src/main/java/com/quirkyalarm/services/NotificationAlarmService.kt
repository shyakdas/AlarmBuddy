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
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.notification.NotificationActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_NOTIFICATION_SERVICE
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_ID
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_NAME

class NotificationAlarmService : JobIntentService() {

    companion object {
        fun enqueueWork(context: Context?, intent: Intent) {
            if (context != null) {
                enqueueWork(
                    context,
                    NotificationAlarmService::class.java,
                    ALARM_NOTIFICATION_SERVICE,
                    intent
                )
            }
        }
    }

    override fun onHandleWork(p0: Intent) {
        sendNotification(p0)
    }

    private fun sendNotification(dataIntent: Intent) {
        val alarmModel = dataIntent.getStringExtra(ALARM_KEY)
        val alarmModelData = Gson().fromJson(alarmModel, AlarmModel::class.java)
        startMusicService(alarmModelData)

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = CHANNEL_ID

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = CHANNEL_NAME
            val importance = NotificationManager.IMPORTANCE_HIGH
            val notificationChannel = NotificationChannel(channelId, channelName, importance)
            manager.createNotificationChannel(notificationChannel)
        }

        val builder = NotificationCompat.Builder(this, channelId)
        builder.setDefaults(Notification.DEFAULT_ALL)
        builder.setOngoing(true)
        builder.setWhen(System.currentTimeMillis())
        builder.priority = Notification.PRIORITY_HIGH
        builder.setSmallIcon(R.drawable.ic_logo)
        builder.setContentTitle("QuirkyAlarm")
        if (alarmModelData.mAlarmLabel.isNotEmpty())
            builder.setContentText(alarmModelData.mAlarmLabel)
        else {
            builder.setContentText("Play the game to OFF the alarm or snooze it")
        }
        builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.ic_logo))
        val intent = Intent(this, NotificationActivity::class.java)
        intent.putExtra(ALARM_KEY, alarmModel)
        val pendingIntent =
            PendingIntent.getActivity(this, 113, intent, PendingIntent.FLAG_UPDATE_CURRENT)
        builder.setContentIntent(pendingIntent)
        builder.setAutoCancel(true)
        manager.notify(115, builder.build())
    }

    private fun startMusicService(alarmModel: AlarmModel) {
        val intent = Intent(this, NotificationSoundService::class.java)
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        }
    }
}