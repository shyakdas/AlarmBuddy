package com.quirkyalarm.screens.notification.fragment

import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import android.util.Log
import android.view.View
import androidx.fragment.app.activityViewModels
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.screens.notification.activity.NotificationStatusActivity
import com.quirkyalarm.screens.notification.viewmodel.NotificationViewModel
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_notification_option.*
import java.time.LocalTime

@AndroidEntryPoint
class NotificationOptionFragment : BaseFragment(R.layout.fragment_notification_option),
    View.OnClickListener {

    private val notificationViewModel: NotificationViewModel by activityViewModels()
    private var alarmId: Int? = -1

    companion object {
        private val TAG = NotificationOptionFragment::class.simpleName
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAlarmData()
        initSetTime()
    }

    private fun initAlarmData() {
        alarmId = notificationViewModel.getAlarmId()
        Log.d(TAG, "AlarmId $alarmId")
    }

    override fun initData() {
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
        updateSnoozeState()
        val intent1 = Intent(ConstantsAndStatics.ACTION_SNOOZE_ALARM)
        activity?.sendBroadcast(intent1)
        val intent = getNotificationStatusActivity()
        intent.putExtra(QuirkyAlarmConstant.IS_SNOOZE_ON, true)
        startActivity(intent)
        activity?.finish()
        activity?.finishAffinity()
    }

    private fun updateSnoozeState() {
        alarmId?.let {
            notificationViewModel.updateSnoozeStatus(it, true)
        }
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.turn_off_layout -> {
                val intent1 = Intent(ConstantsAndStatics.ACTION_CANCEL_ALARM)
                requireActivity().sendBroadcast(intent1)
                navigateToOffAlarm()
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ALARM_OFF,
                    alarmId.toString()
                )
            }

            R.id.snooze_layout -> {
                val intent = Intent(ConstantsAndStatics.ACTION_SNOOZE_ALARM)
                requireActivity().sendBroadcast(intent)
                navigateToSnoozeAlarm()
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.SNOOZE_NOTIFICATION_ALARM,
                    alarmId.toString()
                )
            }
        }
    }
}