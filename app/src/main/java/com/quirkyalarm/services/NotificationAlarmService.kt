package com.quirkyalarm.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaPlayer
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
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_ID
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_NAME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOTIFICATION_REQUEST_CODE
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOTIFICATION_SNOOZE
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGU_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SNOOZE_SERVICE
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SOUND_SERVICE
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.STOP_SNOOZE_SERVICE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_BACKGROUND_RINGING_NOTIFICATION
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.BACKGROUND_MUSIC
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CLICK
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CORRECT_TAP_IN_NOTIFICATION
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.TYPE
import kotlin.math.absoluteValue


class NotificationAlarmService : Service() {
    private lateinit var alarmModelData: AlarmModel
    private var player: MediaPlayer = MediaPlayer()
    private lateinit var alarmModel: String
    private lateinit var manager: NotificationManager
    private val channelId = CHANNEL_ID
    val builder = NotificationCompat.Builder(this, channelId)
    private var timer: CountDownTimer? = null

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        when {
            intent?.getBooleanExtra(SOUND_SERVICE, false)!! -> {
                alarmModel = intent.getStringExtra(ALARM_KEY)!!
                alarmModelData = Gson().fromJson(alarmModel, AlarmModel::class.java)
                playBackgroundMusic()
                showAlarmRingingNotification()
            }
            intent.getBooleanExtra(SNOOZE_SERVICE, false) -> {
                alarmModel = intent.getStringExtra(ALARM_KEY)!!
                alarmModelData = Gson().fromJson(alarmModel, AlarmModel::class.java)
                showSnoozeNotification()
            }

            intent.getBooleanExtra(STOP_SNOOZE_SERVICE, false) -> {
                manager.cancelAll()
                stopForeground(true)
                stopSelf()
                timer?.cancel()
            }
            else -> {
                manager.cancelAll()
                player.stop()
                stopForeground(true)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun showAlarmRingingNotification() {
        Analytics.event(ALARM_BACKGROUND_RINGING_NOTIFICATION).prop(TYPE, BACKGROUND_MUSIC).logEvent()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = CHANNEL_NAME
            val importance = NotificationManager.IMPORTANCE_HIGH
            val notificationChannel = NotificationChannel(channelId, channelName, importance)
            manager.createNotificationChannel(notificationChannel)
        }

        builder.setDefaults(Notification.DEFAULT_ALL)
        builder.setWhen(System.currentTimeMillis())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            builder.priority = NotificationManager.IMPORTANCE_HIGH
        }
        builder.setSmallIcon(R.mipmap.ic_app_logo)
        builder.setContentTitle(getString(R.string.app_name))
        if (alarmModelData.mAlarmLabel.isNotEmpty())
            builder.setContentText(alarmModelData.mAlarmLabel)
        else {
            builder.setContentText(getString(R.string.notification_message))
        }
        builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_app_logo))
        val intent = Intent(this, NotificationActivity::class.java)
        intent.putExtra(ALARM_KEY, alarmModel)
        val pendingIntent =
            PendingIntent.getActivity(
                this,
                NOTIFICATION_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )
        builder.setContentIntent(pendingIntent)
        builder.setAutoCancel(true)
        builder.setCategory(NotificationCompat.CATEGORY_SERVICE)
        startForeground(1001, builder.build())
    }

    private fun showSnoozeNotification() {
        val intent = Intent(this, DismissAlarmActivity::class.java)
        intent.putExtra(ALARM_KEY, alarmModel)
        intent.putExtra(NOTIFICATION_SNOOZE, true)
        val pendingIntent = PendingIntent.getActivity(
            this,
            NOTIFICATION_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_CANCEL_CURRENT
        )

        startTimerToUpdateNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = CHANNEL_NAME
            val importance = NotificationManager.IMPORTANCE_HIGH
            val notificationChannel = NotificationChannel(channelId, channelName, importance)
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
        builder.setAutoCancel(true)
        builder.setContentIntent(pendingIntent)
        builder.setCategory(NotificationCompat.CATEGORY_SERVICE)
        builder.addAction(
            0,
            "Dismiss",
            pendingIntent
        )
        builder.color = ContextCompat.getColor(this, R.color.colorAccent)
        startForeground(1002, builder.build())
    }

    private fun startTimerToUpdateNotification() {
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
                    1002, builder.build()
                )
            }

            override fun onFinish() {
                manager.cancel(1002)
            }
        }.start()
    }

    private fun getActiveThemeDrawable(): Int {
        return when (alarmModelData.themeId) {
            CAT_THEME_KEY -> R.drawable.ic_thumb_kitty_party

            HAMSTER_THEME_KEY -> R.drawable.ic_thumb_hamster

            PENGU_THEME_KEY -> R.drawable.ic_thumb_pengu

            else -> R.drawable.ic_thumb_kitty_party
        }
    }

    private fun playBackgroundMusic() {
        when (alarmModelData.themeId) {
            CAT_THEME_KEY -> {
                player = MediaPlayer.create(this, R.raw.kittyparty)
            }
            HAMSTER_THEME_KEY -> {
                player = MediaPlayer.create(this, R.raw.hamster)
            }
            PENGU_THEME_KEY -> {
                player = MediaPlayer.create(this, R.raw.penguine)
            }
        }
        player.isLooping = true
        player.start()
    }
}