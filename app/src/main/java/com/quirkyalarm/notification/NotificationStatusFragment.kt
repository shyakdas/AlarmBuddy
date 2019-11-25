package com.quirkyalarm.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.services.AlarmReceiver
import com.quirkyalarm.services.NotificationAlarmService
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_OFF
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_SNOOZE_ON
import com.quirkyalarm.utils.QuirkyAlarmManager
import kotlinx.android.synthetic.main.fragment_alarm_status.*

class NotificationStatusFragment : BaseFragment() {
    private var isAlarmOff = false
    private var isSnoozeOn = false
    private lateinit var alarmModel: AlarmModel
    private lateinit var pendingIntent: PendingIntent
    private lateinit var alarmManager: AlarmManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_alarm_status, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initData()
    }

    private fun initData() {
        isAlarmOff = arguments?.getBoolean(IS_ALARM_OFF) ?: false
        isSnoozeOn = arguments?.getBoolean(IS_SNOOZE_ON) ?: false
        alarmModel = arguments?.getParcelable(ALARM_KEY)!!
        if (isAlarmOff) {
            setAlarmOff()
        } else {
            alarmManager =
                activity?.getSystemService(AppCompatActivity.ALARM_SERVICE) as AlarmManager
            initTimer()
            sendNotificationAfterSnooze()
            setSnoozeText()
        }
    }

    private fun setAlarmOff() {
        activity?.let { QuirkyAlarmManager.cancelAlarmManager(it, alarmModel) }
        alarm_status.text = getString(R.string.alarm_off)
        reset_timer.visibility = View.GONE
        alarm_status_icon.setImageDrawable(
            context?.let {
                ContextCompat.getDrawable(
                    it,
                    R.drawable.ic_alarm
                )
            }
        )

        Handler().postDelayed({
            run {
                activity?.finishAffinity()
            }
        }, QuirkyAlarmConstant.SPLASH_CONSTANT)
    }

    private fun setSnoozeText() {
        reset_timer.visibility = View.VISIBLE
        alarm_status.text = getString(R.string.snooze_alarm)
        alarm_status_icon.setImageDrawable(
            context?.let {
                ContextCompat.getDrawable(
                    it,
                    R.drawable.ic_snooze
                )
            }
        )

        Handler().postDelayed({
            run {
                startBackgroundService()
                activity?.finishAffinity()
            }
        }, QuirkyAlarmConstant.SNOOZE_CONSTAST)
    }

    private fun initTimer() {
        object : CountDownTimer(snoozeTime().toLong() * 60 * 1000, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                val min = (millisUntilFinished / 1000) / 60
                val seconds = ((millisUntilFinished / 1000) % 60)
                reset_timer?.text = "Resets in: $min:$seconds"
            }

            override fun onFinish() {
                // No need to do any thing
            }
        }.start()
    }

    private fun sendNotificationAfterSnooze() {
        val intent = Intent(activity, AlarmReceiver::class.java)
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        pendingIntent =
            PendingIntent.getBroadcast(activity, 0, intent, 0)

        val currentTime = System.currentTimeMillis()
        alarmModel.snoozeModel
        val snoozeDuration = snoozeTime() * 60 * 1000
        alarmManager.set(AlarmManager.RTC, currentTime + snoozeDuration, pendingIntent)
    }

    private fun snoozeTime(): Int {
        return alarmModel.snoozeModel.replace("min", "").trim().toInt()
    }

    private fun startBackgroundService() {
        val intent = Intent(activity, NotificationAlarmService::class.java)
        intent.putExtra(QuirkyAlarmConstant.SOUND_SERVICE, true)
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        activity?.startService(intent)
    }
}