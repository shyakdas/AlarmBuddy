package com.quirkyalarm.services

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.annotation.Nullable
import androidx.core.app.NotificationCompat
import com.quirkyalarm.R
import com.quirkyalarm.activity.notification.NotificationActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant


class AlarmTriggerService : Service() {

    companion object {
        val CHANNEL_ID = "FOREGROUND_NOTIFICATION_SERVICE"
    }

    private var isRepeatOn = false

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        if (intent.getBooleanExtra("TRIGGER_ALARM", false)) {
            sendNotification(intent)
            isRepeatOn = intent.getBooleanExtra("IS_REPEAT", false)
        } else {
            createNotificationChannel()
            val notificationIntent = Intent(this, NotificationActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                this,
                0, notificationIntent, 0
            )
            val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Foreground Service")
                .setSmallIcon(R.mipmap.ic_app_logo)
                .setContentIntent(pendingIntent)
                .build()
            startForeground(1, notification)
        }
        //do heavy work on a background thread
        //stopSelf();
        return START_STICKY
    }

    private fun sendNotification(dataIntent: Intent) {
        val alarmModel = dataIntent.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
        val intent = Intent(this, NotificationActivity::class.java)
        intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, alarmModel)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)

        if (!isRepeatOn) {
            stopSelf()
        }
    }

    @Nullable
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Foreground Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(
                NotificationManager::class.java
            )
            manager.createNotificationChannel(serviceChannel)
        }
    }
}