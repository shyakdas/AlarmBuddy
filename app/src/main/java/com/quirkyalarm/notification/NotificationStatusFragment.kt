package com.quirkyalarm.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.support.v4.content.ContextCompat
import android.support.v7.app.AppCompatActivity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.services.AlarmReceiver
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_OFF
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_SNOOZE_ON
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
        initTimer()
        alarmManager = activity?.getSystemService(AppCompatActivity.ALARM_SERVICE) as AlarmManager
    }

    private fun initData() {
        isAlarmOff = arguments?.getBoolean(IS_ALARM_OFF) ?: false
        isSnoozeOn = arguments?.getBoolean(IS_SNOOZE_ON) ?: false
        if (isAlarmOff) {
            setAlarmOff()
        } else {
            setResetText()
        }
    }

    private fun setAlarmOff() {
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
    }

    private fun setResetText() {
        reset_timer.visibility = View.VISIBLE
        alarm_status.text = getString(R.string.snooze_alarm)
        alarmModel = arguments?.getParcelable(ALARM_KEY)!!
        alarm_status_icon.setImageDrawable(
            context?.let {
                ContextCompat.getDrawable(
                    it,
                    R.drawable.ic_snooze
                )
            }
        )
    }

    private fun initTimer() {
        object : CountDownTimer(1 * 60 * 1000, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                val min = (millisUntilFinished / 1000) / 60
                val seconds = ((millisUntilFinished / 1000) % 60)
                reset_timer.text = "$min:$seconds"
            }

            override fun onFinish() {
                activity?.finish()
                val intent = Intent(activity, AlarmReceiver::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
                pendingIntent =
                    PendingIntent.getBroadcast(activity, 0, intent, 0)
                alarmManager.set(AlarmManager.RTC, 1, pendingIntent)
            }
        }.start()
    }
}