package com.quirkyalarm.services

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.support.v4.app.JobIntentService
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_SOUND_SERVICE

class NotificationSoundService : JobIntentService() {
    private lateinit var player: MediaPlayer

    companion object {
        fun enqueueWork(context: Context?, intent: Intent) {
            if (context != null) {
                enqueueWork(
                    context,
                    NotificationSoundService::class.java,
                    ALARM_SOUND_SERVICE,
                    intent
                )
            }
        }
    }

    override fun onHandleWork(p0: Intent) {
        val alarmModel = p0.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
        val alarmModelData = Gson().fromJson(alarmModel, AlarmModel::class.java)

        when (alarmModelData.themeId) {
            101 -> {
                player = MediaPlayer.create(this, R.raw.kittyparty)
                player.start()
                player.isLooping = true
            }

            102 -> {
                player = MediaPlayer.create(this, R.raw.kittyparty)
                player.start()
                player.isLooping = true
            }

            103 -> {
                player = MediaPlayer.create(this, R.raw.kittyparty)
                player.start()
                player.isLooping = true
            }
        }
    }
}