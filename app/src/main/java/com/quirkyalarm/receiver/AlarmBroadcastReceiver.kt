package com.quirkyalarm.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.quirkyalarm.service.ServiceRingAlarm
import com.quirkyalarm.service.ServiceUpdateAlarm
import com.quirkyalarm.utils.ConstantsAndStatics
import java.util.*

class AlarmBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ConstantsAndStatics.ACTION_DELIVER_ALARM) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "in.basulabs.shakealarmclock::AlarmRingServiceWakelockTag"
            )
            wakeLock.acquire(60000)
            val intent1 = Intent(context, ServiceRingAlarm::class.java)
                .putExtra(
                    ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS,
                    Objects.requireNonNull(intent.extras)!!
                        .getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)
                )
            ContextCompat.startForegroundService(context, intent1)
        } else if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "in.basulabs.shakealarmclock::AlarmUpdateServiceWakelockTag"
            )
            wakeLock.acquire(60000)
            val intent1 = Intent(context, ServiceUpdateAlarm::class.java)
            ContextCompat.startForegroundService(context, intent1)
        }
    }
}
