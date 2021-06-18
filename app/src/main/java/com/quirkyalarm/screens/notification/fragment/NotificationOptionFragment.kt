package com.quirkyalarm.screens.notification.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import com.quirkyalarm.R
import com.quirkyalarm.screens.base.fragment.BaseFragment
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmEvent
import com.quirkyalarm.utils.WakeLocker
import com.quirkyalarm.screens.home.viewmodel.HomeViewModel
import com.quirkyalarm.screens.notification.activity.NotificationStatusActivity
import com.quirkyalarm.screens.theme.viewmodel.ThemeViewModel
import kotlinx.android.synthetic.main.fragment_notification_option.*

class NotificationOptionFragment : BaseFragment(R.layout.fragment_notification_option),
    View.OnClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private var alarmModel: AlarmModel? = null
    private val converterUtils = ConverterUtils()
    private lateinit var homeViewModel: HomeViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initSetTime()
    }

    override fun initViewModel() {
        themeViewModel =
            ViewModelProvider(activity as FragmentActivity, defaultViewModelProviderFactory).get(
                ThemeViewModel::class.java
            )
        homeViewModel =
            ViewModelProvider(this, defaultViewModelProviderFactory).get(HomeViewModel::class.java)
    }

    override fun initData() {
        alarmModel = arguments?.getParcelable(QuirkyAlarmConstant.ALARM_KEY)
    }

    private fun initSetTime() {
        alarm_time.text = alarmModel?.mAlarmTime
    }

    override fun initView() {
        turn_off_layout.setOnClickListener(this)
        snooze_layout.setOnClickListener(this)
    }

    private fun navigateToOffAlarm() {
        updateAlarm()
        themeViewModel.dismissSnoozeAlarmLogEvent(QuirkyAlarmEvent.SNOOZE_ALARM_EVENT, alarmModel)
        WakeLocker.release()
        themeViewModel.setTurnOffAlarm(true)
        val intent = getNotificationStatusActivity()
        intent.putExtra(QuirkyAlarmConstant.IS_ALARM_OFF, true)
        intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, alarmModel)
        activity?.startActivity(intent)
        activity?.finish()
        activity?.finishAffinity()
    }

    private fun updateAlarm(){
        val alarmRepeatDaysArrayList = converterUtils.jsonToRepeatItemList(alarmModel!!.mAlarmRepeatDays)
        val selectedRepeatList=ArrayList<RepeatModel>()
        alarmRepeatDaysArrayList?.forEach {
            if (it.isSelected){
                selectedRepeatList.add(it)
            }
        }

        if (selectedRepeatList.isNullOrEmpty()){
            homeViewModel.updateAlarmStatus(alarmModel!!.alarm_time_millis,false)
        }else{
           // TODO Set alarm
        }
    }

    private fun getNotificationStatusActivity(): Intent {
        return Intent(activity, NotificationStatusActivity::class.java)
    }

    private fun navigateToSnoozeAlarm() {
        updateAlarm()
        themeViewModel.dismissSnoozeAlarmLogEvent(QuirkyAlarmEvent.ALARM_OFF_EVENT, alarmModel)
        WakeLocker.release()
        themeViewModel.setSnoozeAlarm(true)
        val intent = getNotificationStatusActivity()
        intent.putExtra(QuirkyAlarmConstant.IS_SNOOZE_ON, true)
        intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, alarmModel)
        startActivity(intent)
        activity?.finish()
        activity?.finishAffinity()
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.turn_off_layout -> navigateToOffAlarm()

            R.id.snooze_layout -> navigateToSnoozeAlarm()
        }
    }
}