package com.quirkyalarm.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.activity.dismissalarm.DismissAlarmActivity
import com.quirkyalarm.activity.notification.NotificationActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_NAME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOTIFICATION_SNOOZE
import com.quirkyalarm.utils.QuirkyAlarmEvent
import kotlin.math.absoluteValue

class SnoozeService : Service() {

    private lateinit var alarmModelData: AlarmModel
    private lateinit var alarmModel: String
    private lateinit var manager: NotificationManager
    private var timer: CountDownTimer? = null
    private var osKilledService = true

    companion object {
        const val NOTIFICATION_ID = 1007
        const val CHANNEL_ID = "Snooze Time"
    }

    val builder = NotificationCompat.Builder(this, CHANNEL_ID)

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (intent?.getBooleanExtra(QuirkyAlarmConstant.SNOOZE_SERVICE, false)!!) {
            alarmModel = intent.getStringExtra(ALARM_KEY)!!
            alarmModelData = Gson().fromJson(alarmModel, AlarmModel::class.java)
            showSnoozeNotification(intent)
        } else {
            stopSelf()
        }
        return START_STICKY
    }

    private fun showSnoozeNotification(dataIntent: Intent) {
        val intent = Intent(this, DismissAlarmActivity::class.java)
        intent.putExtra(ALARM_KEY, alarmModel)
        intent.putExtra(NOTIFICATION_SNOOZE, true)
        startTimerToUpdateNotification(dataIntent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = CHANNEL_NAME
            val importance = NotificationManager.IMPORTANCE_HIGH
            val notificationChannel = NotificationChannel(CHANNEL_ID, channelName, importance)
            notificationChannel.setSound(null, null)
            manager.createNotificationChannel(notificationChannel)
        }

        builder.setDefaults(Notification.DEFAULT_ALL)
        builder.setWhen(System.currentTimeMillis())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            builder.priority = NotificationManager.IMPORTANCE_HIGH
        }
        builder.setSmallIcon(R.drawable.ic_home_app)
        builder.setContentTitle(getString(R.string.app_name))
        builder.setLargeIcon(BitmapFactory.decodeResource(resources, getActiveThemeDrawable()))
        builder.setAutoCancel(false)
        builder.setCategory(NotificationCompat.CATEGORY_SERVICE)
        builder.addAction(
            0,
            getString(R.string.dismiss_notification),
            PendingIntent.getActivity(
                this,
                QuirkyAlarmConstant.NOTIFICATION_REQUEST_CODE_FOR_SNOOZE_SERVICE,
                intent,
                PendingIntent.FLAG_CANCEL_CURRENT
            )
        )
        builder.color = ContextCompat.getColor(this, R.color.colorAccent)
        startForeground(NOTIFICATION_ID, builder.build())
    }

    private fun startTimerToUpdateNotification(dataIntent: Intent) {
        timer = object : CountDownTimer(alarmModelData.snoozeTime.toLong() * 60 * 1000, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                var minTime: String
                var secondsTime: String
                val min = (millisUntilFinished / 1000) / 60
                val seconds = ((millisUntilFinished / 1000) % 60)
                manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                var numMessages = 0
                minTime = if (min.absoluteValue in 0..9) {
                    "0".plus(min)
                } else {
                    min.toString()
                }
                secondsTime = if (seconds.absoluteValue in 0..9) {
                    "0".plus(seconds)
                } else {
                    seconds.toString()
                }
                minTime = minTime.plus("m")
                secondsTime = secondsTime.plus("s")
                builder.setContentText("Snoozed for $minTime:$secondsTime")
                    .setNumber(++numMessages)
                builder.setOnlyAlertOnce(true)
                manager.notify(
                    NOTIFICATION_ID, builder.build()
                )
            }

            override fun onFinish() {
                osKilledService = false
                manager.cancel(NOTIFICATION_ID)
                timer?.cancel()
                sendNotification(dataIntent)
                stopSelf()
            }
        }.start()
    }

    private fun sendNotification(dataIntent: Intent) {
        val alarmModel = dataIntent.getStringExtra(ALARM_KEY)
        val intent = Intent(this, NotificationActivity::class.java)
        intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, alarmModel)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
    }

    private fun getActiveThemeDrawable(): Int {
        return when (alarmModelData.themeId) {
            QuirkyAlarmConstant.CAT_THEME_KEY -> R.drawable.ic_thumb_kitty_party

            QuirkyAlarmConstant.HAMSTER_THEME_KEY -> R.drawable.ic_thumb_hamster

            QuirkyAlarmConstant.PENGU_THEME_KEY -> R.drawable.ic_thumb_pengu

            else -> R.drawable.ic_thumb_kitty_party
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        sendServiceAnalytics(osKilledService)
    }

    private fun sendServiceAnalytics(isServiceKilledAutomatically: Boolean) {
        if (isServiceKilledAutomatically) {
            Analytics.event(QuirkyAlarmEvent.SNOOZE_SERVICE_KILLED_BY_OS).logEvent()
        } else {
            Analytics.event(QuirkyAlarmEvent.SNOOZE_SERVICE_KILLED_USER).logEvent()
        }
    }
}