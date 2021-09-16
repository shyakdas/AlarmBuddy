package com.quirkyalarm.screens.notification.activity

import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.view.View
import androidx.core.content.ContextCompat
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import kotlinx.android.synthetic.main.fragment_alarm_status.*


class NotificationStatusActivity : BaseActivity(R.layout.fragment_alarm_status) {
    private var isAlarmOff = false
    private var isSnoozeOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initData()
    }

    private fun initData() {
        isAlarmOff = intent.getBooleanExtra(QuirkyAlarmConstant.IS_ALARM_OFF, false)
        isSnoozeOn = intent.getBooleanExtra(QuirkyAlarmConstant.IS_SNOOZE_ON, false)
        if (isAlarmOff) {
            alarm_status.text = getString(R.string.alarm_off)
            reset_timer.visibility = View.GONE
            alarm_status_icon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_alarm))
            finishActivity()
        } else {
            setSnoozeText()
        }
    }

    private fun setSnoozeText() {
        reset_timer.visibility = View.VISIBLE
        alarm_status.text = getString(R.string.snooze_alarm)
        alarm_status_icon.setImageDrawable(
            ContextCompat.getDrawable(this, R.drawable.ic_snooze)
        )
        finishActivity()
    }

    private fun finishActivity() {
        Handler().postDelayed({
            run {
                finishAndRemoveTask()
            }
        }, QuirkyAlarmConstant.SNOOZE_CONSTANT)
    }
}