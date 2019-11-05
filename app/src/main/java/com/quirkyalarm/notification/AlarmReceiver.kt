package com.quirkyalarm.notification

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.support.v4.content.WakefulBroadcastReceiver


class AlarmReceiver : WakefulBroadcastReceiver() {

    override fun onReceive(p0: Context?, p1: Intent?) {
        //this will sound the alarm tone
        //this will sound the alarm once, if you wish to
        //raise alarm in loop continuously then use MediaPlayer and setLooping(true)
        var alarmUri: Uri? = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        if (alarmUri == null) {
            alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }
        val ringtone = RingtoneManager.getRingtone(p0, alarmUri)
        ringtone.play()

        //this will send a notification message
        val comp = p0?.packageName?.let {
            ComponentName(
                it,
                AlarmService::class.java.name
            )
        }
        WakefulBroadcastReceiver.startWakefulService(p0, p1?.setComponent(comp))
        resultCode = Activity.RESULT_OK
    }
}