package com.quirkyalarm.screens.notification.fragment

import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import android.view.View
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.screens.notification.activity.NotificationStatusActivity
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.QuirkyAlarmConstant
import kotlinx.android.synthetic.main.activity_notification.*
import kotlinx.android.synthetic.main.fragment_notification_option.*
import kotlinx.android.synthetic.main.fragment_notification_option.alarm_time
import java.time.LocalTime

class NotificationOptionFragment : BaseFragment(R.layout.fragment_notification_option),
    View.OnClickListener {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initSetTime()
    }

    override fun initData() {
        //  alarmModel = arguments?.getParcelable(QuirkyAlarmConstant.ALARM_KEY)
    }

    private fun initSetTime() {
        val localTime = LocalTime.now()
        if (DateFormat.is24HourFormat(requireContext())) {
            alarm_time.text = resources.getString(
                R.string.time_24hour,
                localTime.hour, localTime.minute
            )
        } else {
            val amPm = if (localTime.hour < 12) "AM" else "PM"
            when (localTime.hour) {
                in 1..12 -> {
                    alarm_time.text = resources.getString(
                        R.string.time_12hour,
                        localTime.hour, localTime.minute, amPm
                    )
                }
                in 13..23 -> {
                    alarm_time.text = resources.getString(
                        R.string.time_12hour,
                        localTime.hour - 12, localTime.minute, amPm
                    )
                }
                else -> {
                    alarm_time.text = resources.getString(
                        R.string.time_12hour,
                        localTime.hour + 12, localTime.minute, amPm
                    )
                }
            }
        }
    }

    override fun initView() {
        turn_off_layout.setOnClickListener(this)
        snooze_layout.setOnClickListener(this)
    }

    private fun navigateToOffAlarm() {
        val intent = getNotificationStatusActivity()
        intent.putExtra(QuirkyAlarmConstant.IS_ALARM_OFF, true)
        activity?.startActivity(intent)
        activity?.finish()
        activity?.finishAffinity()
    }

    private fun getNotificationStatusActivity(): Intent {
        return Intent(activity, NotificationStatusActivity::class.java)
    }

    private fun navigateToSnoozeAlarm() {
        val intent = getNotificationStatusActivity()
        intent.putExtra(QuirkyAlarmConstant.IS_SNOOZE_ON, true)
        startActivity(intent)
        activity?.finish()
        activity?.finishAffinity()
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.turn_off_layout -> {
                val intent1 = Intent(ConstantsAndStatics.ACTION_CANCEL_ALARM)
                requireActivity().sendBroadcast(intent1)
                navigateToOffAlarm()
            }

            R.id.snooze_layout -> {
                val intent = Intent(ConstantsAndStatics.ACTION_SNOOZE_ALARM)
                requireActivity().sendBroadcast(intent)
                navigateToSnoozeAlarm()
            }
        }
    }
}