package com.quirkyalarm.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.util.Log
import androidx.annotation.Nullable
import androidx.core.app.NotificationCompat
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.activity.home.HomeActivity
import com.quirkyalarm.activity.notification.NotificationActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmEvent

class AlarmTriggerService : Service() {

    companion object {
        const val CHANNEL_ID = "FOREGROUND_NOTIFICATION_SERVICE"
        const val NOTIFICATION_ID = 1005
    }

    private lateinit var manager: NotificationManager
    private val builder = NotificationCompat.Builder(this, CHANNEL_ID)
    private var timer: CountDownTimer? = null
    private var osKilledService = true

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            when {
                it.getBooleanExtra(QuirkyAlarmConstant.TRIGGER_ALARM, false) -> {
                    val alarmModel = it.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
                    val alarmData: AlarmModel = Gson().fromJson(alarmModel, AlarmModel::class.java)
                    val remainingAlarmTime =
                        it.getStringExtra(QuirkyAlarmConstant.REMAINING_ALARM_TIME)
                    val counterDownTimerMaxTime = remainingAlarmTime?.toLong()!!
                    timer = object : CountDownTimer(counterDownTimerMaxTime, 60000) {

                        override fun onTick(millisUntilFinished: Long) {
                            Log.e("TAG", "onTick")
                        }

                        override fun onFinish() {
                            timer?.cancel()
                            stopSelf()
                            osKilledService = false
                            sendNotification(it)
                        }
                    }.start()

                    createNotificationChannel()
                    val notificationIntent = Intent(this, HomeActivity::class.java)
                    val pendingIntent =
                        PendingIntent.getActivity(
                            this,
                            QuirkyAlarmConstant.NOTIFICATION_REQUEST_CODE_FOR_BACKGROUND_SERVICE,
                            notificationIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT
                        )
                    builder.setContentIntent(pendingIntent)
                    builder.setContentTitle("Next alarm at ${alarmData.mAlarmTime}")
                    builder.setSmallIcon(R.drawable.ic_home_app)
                    builder.setAutoCancel(false)
                    builder.setShowWhen(true)
                    builder.priority = Notification.PRIORITY_HIGH
                    builder.setWhen(System.currentTimeMillis())
                    startForeground(NOTIFICATION_ID, builder.build())
                }
                it.getBooleanExtra(QuirkyAlarmConstant.DELETE_NOTIFICATION, false) -> {
                    stopSelf()
                    timer?.cancel()
                    osKilledService = false
                    stopForeground(true)
                }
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
                "Quirky Alarm Service",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            serviceChannel.setSound(null, null)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        sendServiceAnalytics(osKilledService)
    }

    private fun sendServiceAnalytics(isServiceKilledAutomatically: Boolean) {
        if (isServiceKilledAutomatically) {
            Analytics.event(QuirkyAlarmEvent.ALARM_SERVICE_KILLED_BY_OS).logEvent()
        } else {
            Analytics.event(QuirkyAlarmEvent.ALARM_SERVICE_KILLED_USER).logEvent()
        }
    }
}