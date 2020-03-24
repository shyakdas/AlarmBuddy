package com.quirkyalarm.fragment.notification

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.ViewModelProviders
import com.quirkyalarm.R
import com.quirkyalarm.fragment.base.BaseFragment
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_OFF
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_SNOOZE_ON
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_OFF
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.SNOOZE_ALARM
import com.quirkyalarm.utils.WakeLocker
import com.quirkyalarm.viewmodel.theme.ThemeViewModel
import kotlinx.android.synthetic.main.fragment_notification_option.*

class NotificationOptionFragment : BaseFragment(), View.OnClickListener {
    private lateinit var fragmentManager: FragmentTransaction
    private lateinit var notificationStatusFragment: NotificationStatusFragment
    private lateinit var themeViewModel: ThemeViewModel
    private var alarmModel: AlarmModel? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_notification_option, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initData()
        initSetTime()
        initHomeViewModel()
    }

    private fun initData() {
        alarmModel = arguments?.getParcelable(ALARM_KEY)
    }

    private fun initSetTime() {
        alarm_time.text = alarmModel?.mAlarmTime
    }

    private fun initHomeViewModel() {
        themeViewModel =
            ViewModelProviders.of(activity as FragmentActivity).get(ThemeViewModel::class.java)
    }

    private fun initView() {
        turn_off_layout.setOnClickListener(this)
        snooze_layout.setOnClickListener(this)
        notificationStatusFragment =
            NotificationStatusFragment()
    }

    private fun navigateToOffAlarm() {
        themeViewModel.dismissSnoozeAlarmLogEvent(SNOOZE_ALARM, alarmModel)
        WakeLocker.release()
        val bundle = Bundle()
        bundle.putBoolean(IS_ALARM_OFF, true)
        bundle.putParcelable(ALARM_KEY, alarmModel)
        notificationStatusFragment.arguments = bundle
        themeViewModel.setTurnOffAlarm(true)
        fragmentManager = childFragmentManager.beginTransaction()
        fragmentManager.replace(R.id.notification_status, notificationStatusFragment)
        fragmentManager.commitAllowingStateLoss()
    }

    private fun navigateToSnoozeAlarm() {
        themeViewModel.dismissSnoozeAlarmLogEvent(ALARM_OFF, alarmModel)
        WakeLocker.release()
        val bundle = Bundle()
        bundle.putBoolean(IS_SNOOZE_ON, true)
        bundle.putParcelable(ALARM_KEY, alarmModel)
        notificationStatusFragment.arguments = bundle
        themeViewModel.setSnoozeAlarm(true)
        fragmentManager = childFragmentManager.beginTransaction()
        fragmentManager.replace(R.id.notification_status, notificationStatusFragment)
        fragmentManager.commitAllowingStateLoss()
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.turn_off_layout -> navigateToOffAlarm()

            R.id.snooze_layout -> navigateToSnoozeAlarm()
        }
    }
}