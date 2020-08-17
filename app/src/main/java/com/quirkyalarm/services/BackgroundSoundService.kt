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
import com.quirkyalarm.activity.notification.NotificationActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CHANNEL_NAME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOTIFICATION_REQUEST_CODE_FOR_BACKGROUND_SERVICE
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGU_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_BACKGROUND_RINGING_NOTIFICATION_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.BACKGROUND_MUSIC_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.TYPE

class BackgroundSoundService : Service() {
    private lateinit var alarmModelData: AlarmModel
    private var player: MediaPlayer = MediaPlayer()
    private lateinit var alarmModel: String
    private lateinit var manager: NotificationManager

    companion object {
        const val CHANNEL_ID = "Alarm Ringing Service"
        const val NOTIFICATION_ID = 1006
    }

    private val builder = NotificationCompat.Builder(this, CHANNEL_ID)

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (intent?.getBooleanExtra(QuirkyAlarmConstant.SOUND_SERVICE, false)!!) {
            alarmModel = intent.getStringExtra(ALARM_KEY)!!
            alarmModelData = Gson().fromJson(alarmModel, AlarmModel::class.java)
            playBackgroundMusic()
            showAlarmRingingNotification()
        } else {
            stopSelf()
        }
        return START_STICKY
    }

    private fun showAlarmRingingNotification() {
        Analytics.event(ALARM_BACKGROUND_RINGING_NOTIFICATION_EVENT)
            .prop(TYPE, BACKGROUND_MUSIC_EVENT)
            .logEvent()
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
                QuirkyAlarmConstant.NOTIFICATION_REQUEST_CODE_FOR_ALARM_SERVICE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )
        builder.setContentIntent(pendingIntent)
        builder.setAutoCancel(true)
        builder.setCategory(NotificationCompat.CATEGORY_SERVICE)
        startForeground(NOTIFICATION_ID, builder.build())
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

    override fun onDestroy() {
        super.onDestroy()
        player.stop()
    }
}