package com.quirkyalarm.services

import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.IBinder
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.QuirkyAlarmConstant

class NotificationSoundService : Service() {
    private lateinit var player: MediaPlayer

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmModel = intent?.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
        val alarmModelData = Gson().fromJson(alarmModel, AlarmModel::class.java)

        when (alarmModelData.themeId) {
            101 -> {
                player = MediaPlayer.create(this, R.raw.kittyparty)
            }

            102 -> {
                player = MediaPlayer.create(this, R.raw.kittyparty)
            }

            103 -> {
                player = MediaPlayer.create(this, R.raw.kittyparty)
            }
        }
        player.start()
        player.isLooping = true
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        player.stop()
    }
}