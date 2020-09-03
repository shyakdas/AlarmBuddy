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
import com.quirkyalarm.activity.home.HomeActivity
import com.quirkyalarm.activity.notification.NotificationActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.QuirkyAlarmConstant

class AlarmTriggerService : Service() {

    companion object {
        const val CHANNEL_ID = "FOREGROUND_NOTIFICATION_SERVICE"
        const val NOTIFICATION_ID = 1005
    }

    private lateinit var manager: NotificationManager
    val builder = NotificationCompat.Builder(this, CHANNEL_ID)
    private var timer: CountDownTimer? = null

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        when {
            intent.getBooleanExtra(QuirkyAlarmConstant.TRIGGER_ALARM, false) -> {
                val alarmModel = intent.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
                val alarmData: AlarmModel = Gson().fromJson(alarmModel, AlarmModel::class.java)
                val remainingAlarmTime =
                    intent.getStringExtra(QuirkyAlarmConstant.REMAINING_ALARM_TIME)
                val counterDownTimerMaxTime = remainingAlarmTime?.toLong()!!
                timer = object : CountDownTimer(counterDownTimerMaxTime, 60000) {

                    override fun onTick(millisUntilFinished: Long) {
                    }

                    override fun onFinish() {
                        timer?.start()
                        sendNotification(intent)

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
                builder.setContentTitle("Alarm set at ${alarmData.mAlarmTime}")
                builder.setSmallIcon(R.drawable.ic_home_app)
                builder.setAutoCancel(false)
                builder.setShowWhen(true)
                builder.priority = Notification.PRIORITY_HIGH
                builder.setWhen(System.currentTimeMillis())
                startForeground(NOTIFICATION_ID, builder.build())
            }
            intent.getBooleanExtra(QuirkyAlarmConstant.DELETE_NOTIFICATION, false) -> {
                stopSelf()
                stopForeground(true)
            }
        }
        return START_STICKY
    }

    private fun weekOfDays(repeatModel: RepeatModel): Int {
        when (repeatModel.days) {
            QuirkyAlarmConstant.SUNDAY -> return 1
            QuirkyAlarmConstant.MONDAY -> return 2
            QuirkyAlarmConstant.TUESDAY -> return 3
            QuirkyAlarmConstant.WEDNESDAY -> return 4
            QuirkyAlarmConstant.THURSDAY -> return 5
            QuirkyAlarmConstant.FRIDAY -> return 6
            QuirkyAlarmConstant.SATURDAY -> return 7
        }
        return 1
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
    }
}