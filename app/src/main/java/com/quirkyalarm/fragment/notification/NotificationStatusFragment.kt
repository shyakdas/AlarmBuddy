package com.quirkyalarm.fragment.notification

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.fragment.base.BaseFragment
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


class NotificationStatusFragment : BaseFragment() {
    private var isAlarmOff = false
    private var isSnoozeOn = false
    private var alarmModel: AlarmModel? = null
    private lateinit var pendingIntent: PendingIntent
    private val converterUtils = ConverterUtils()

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
        alarmModel = arguments?.getParcelable(ALARM_KEY)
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
            activity?.let {
                QuirkyAlarmManager.getInstance().cancelAlarmManager(it, alarmModel as AlarmModel)
            }
        }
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
        sendSnoozeNotification()
        finishTheActivity()
    }

    private fun finishTheActivity() {
        Handler().postDelayed({
            run {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    activity?.finishAffinity()
                    activity?.finish()
                    activity?.finishAndRemoveTask()
                } else {
                    activity?.finish()
                    activity?.finishAffinity()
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
        val intent = Intent(activity, AlarmReceiver::class.java)
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        pendingIntent =
            PendingIntent.getBroadcast(activity, 0, intent, 0)
        QuirkyAlarmManager.getInstance().setAlarmManagerForSnooze(context, alarmModel)
    }

    private fun sendSnoozeNotification() {
        val intent = Intent(activity, NotificationAlarmService::class.java)
        intent.putExtra(SNOOZE_SERVICE, true)
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        activity?.startService(intent)
    }
}