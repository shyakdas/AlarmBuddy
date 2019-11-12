package com.quirkyalarm.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.support.v4.app.NotificationCompat
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.notification.NotificationActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_ID
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_NAME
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
        if (intent?.getBooleanExtra(SOUND_SERVICE, false)!!) {
            alarmModel = intent.getStringExtra(ALARM_KEY)!!
            alarmModelData = Gson().fromJson(alarmModel, AlarmModel::class.java)
            playBackgroundMusic()
            sendNotification()
        } else {
            manager.cancelAll()
            player.stop()
            stopForeground(true)
            stopSelf()
        }
        return START_STICKY
    }

    private fun sendNotification() {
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
        builder.setCategory(NotificationCompat.CATEGORY_SERVICE)
        startForeground(1001, builder.build())
    }

    private fun playBackgroundMusic() {
        when (alarmModelData.themeId) {
            101 -> {
                player = MediaPlayer.create(this, R.raw.kittyparty)
            }
            102 -> {
                player = MediaPlayer.create(this, R.raw.hamster)
            }
            103 -> {
                player = MediaPlayer.create(this, R.raw.penguine)
            }
        }
        player.isLooping = true
        player.start()
    }
}