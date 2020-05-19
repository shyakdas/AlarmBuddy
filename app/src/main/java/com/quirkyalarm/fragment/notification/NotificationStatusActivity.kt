package com.quirkyalarm.fragment.notification

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.view.View
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.services.AlarmReceiver
import com.quirkyalarm.services.NotificationAlarmService
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_OFF
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_SNOOZE_ON
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SNOOZE_SERVICE
import com.quirkyalarm.utils.QuirkyAlarmManager
import kotlinx.android.synthetic.main.fragment_alarm_status.*


class NotificationStatusActivity : BaseActivity(R.layout.fragment_alarm_status) {
    private var isAlarmOff = false
    private var isSnoozeOn = false
    private var alarmModel: AlarmModel? = null
    private lateinit var pendingIntent: PendingIntent
    private val converterUtils = ConverterUtils()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initData()
    }

    override fun initViewModel() {
        // No Need
    }

    override fun initAlarmManager() {
        // No Need
    }

    private fun initData() {
        isAlarmOff = intent.getBooleanExtra(IS_ALARM_OFF, false)
        isSnoozeOn = intent.getBooleanExtra(IS_SNOOZE_ON, false)
        alarmModel = intent.getParcelableExtra(ALARM_KEY)
        if (isAlarmOff) {
            setAlarmOff()
        } else {
            initTimer()
            sendNotificationAfterSnooze()
            setSnoozeText()
        }
    }

    private fun setAlarmOff() {
        val selectedRepeatDays = ArrayList<Int>()
        val repeatDays: ArrayList<RepeatModel> =
            converterUtils.jsonToRepeatItemList(alarmModel?.mAlarmRepeatDays as String) as ArrayList<RepeatModel>
        repeatDays.forEach {
            if (it.isSelected) {
                selectedRepeatDays.add(1)
            }
        }

        if (selectedRepeatDays.isEmpty()) {
            QuirkyAlarmManager.getInstance().cancelAlarmManager(this, alarmModel as AlarmModel)
        }
        alarm_status.text = getString(R.string.alarm_off)
        reset_timer.visibility = View.GONE
        alarm_status_icon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_alarm))
        finishActivity()
    }

    private fun setSnoozeText() {
        reset_timer.visibility = View.VISIBLE
        alarm_status.text = getString(R.string.snooze_alarm)
        alarm_status_icon.setImageDrawable(
            ContextCompat.getDrawable(this, R.drawable.ic_snooze)
        )
        sendSnoozeNotification()
        finishActivity()
    }

    private fun finishActivity() {
        Handler().postDelayed({
            run {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    finishAndRemoveTask()
                }
            }
        }, QuirkyAlarmConstant.SNOOZE_CONSTANT)
    }

    private fun initTimer() {
        object : CountDownTimer(alarmModel?.snoozeTime!!.toLong() * 60 * 1000, 1000) {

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
        val intent = Intent(this, AlarmReceiver::class.java)
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        pendingIntent =
            PendingIntent.getBroadcast(this, 0, intent, 0)
        QuirkyAlarmManager.getInstance().setAlarmManagerForSnooze(this, alarmModel)
    }

    private fun sendSnoozeNotification() {
        val intent = Intent(this, NotificationAlarmService::class.java)
        intent.putExtra(SNOOZE_SERVICE, true)
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        startService(intent)
    }
}