package com.quirkyalarm.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent


class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, p1: Intent?) {
        val intent = Intent(context, AlarmService::class.java)
        AlarmService.enqueueWork(context, intent)
    }
}