package com.quirkyalarm.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.activity.notification.NotificationActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_ID
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_NAME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOTIFICATION_REQUEST_CODE
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGU_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SNOOZE_SERVICE
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SOUND_SERVICE

class NotificationAlarmService : Service() {
    private lateinit var alarmModelData: AlarmModel
    private var player: MediaPlayer = MediaPlayer()
    private lateinit var alarmModel: String
    private lateinit var manager: NotificationManager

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
                sendNotification(true)
            }
            intent.getBooleanExtra(SNOOZE_SERVICE, false) -> {
                alarmModel = intent.getStringExtra(ALARM_KEY)!!
                alarmModelData = Gson().fromJson(alarmModel, AlarmModel::class.java)
                sendNotification(false)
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

    private fun sendNotification(isNotificationClickable: Boolean) {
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
        if (isNotificationClickable) {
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
        }
        builder.setAutoCancel(true)
        builder.setCategory(NotificationCompat.CATEGORY_SERVICE)
        startForeground(1001, builder.build())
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