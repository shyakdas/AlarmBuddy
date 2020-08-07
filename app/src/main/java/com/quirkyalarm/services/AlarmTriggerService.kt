package com.quirkyalarm.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import androidx.annotation.Nullable
import androidx.core.app.NotificationCompat
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.activity.notification.NotificationActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import java.util.*
import kotlin.math.absoluteValue


class AlarmTriggerService : Service() {

    companion object {
        val CHANNEL_ID = "FOREGROUND_NOTIFICATION_SERVICE"
    }

    private var timer: CountDownTimer? = null

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        when {
            intent.getBooleanExtra(QuirkyAlarmConstant.TRIGGER_ALARM, false) -> {
                val alarmModel = intent.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
                val alarmData: AlarmModel = Gson().fromJson(alarmModel, AlarmModel::class.java)


                val calendar = Calendar.getInstance()
                calendar.timeInMillis = alarmData.alarm_time_millis

                val timerDuration = alarmData.alarm_time_millis - Calendar.getInstance().timeInMillis

                timer = object : CountDownTimer(timerDuration, 1000) {

                    override fun onTick(millisUntilFinished: Long) {

                    }

                    override fun onFinish() {
                        sendNotification(intent)
                    }
                }.start()

                createNotificationChannel()
                val notificationIntent = Intent(this, NotificationActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    0, notificationIntent, 0
                )
                val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle(alarmData.mAlarmTime)
                    .setSmallIcon(R.mipmap.ic_app_logo)
                    .setContentIntent(pendingIntent)
                    .build()
                startForeground(1, notification)
            }
            intent.getBooleanExtra(QuirkyAlarmConstant.DELETE_NOTIFICATION, false) -> {
                stopSelf()
                stopForeground(true)
            }
        }
        return START_STICKY
    }

    private fun sendNotification(dataIntent: Intent) {
        val alarmModel = dataIntent.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
        val intent = Intent(this, NotificationActivity::class.java)
        intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, alarmModel)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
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