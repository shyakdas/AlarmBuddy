package com.quirkyalarm.notification

import android.os.Bundle
import android.os.Handler
import android.support.v4.content.ContextCompat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_OFF
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_SNOOZE_ON
import kotlinx.android.synthetic.main.fragment_alarm_status.*

class NotificationStatusFragment : BaseFragment() {
    private var isAlarmOff = false
    private var isSnoozeOn = false
    private lateinit var alarmModel: AlarmModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_alarm_status, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initData()
    }

    private fun initData() {
        isAlarmOff = arguments?.getBoolean(IS_ALARM_OFF) ?: false
        isSnoozeOn = arguments?.getBoolean(IS_SNOOZE_ON) ?: false

        if (isAlarmOff) {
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
        } else {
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
    }

    fun initView() {
        Handler().postDelayed({
            run {
                activity?.finish()
            }
        }, QuirkyAlarmConstant.ALARM_CONSTANT)
    }
}