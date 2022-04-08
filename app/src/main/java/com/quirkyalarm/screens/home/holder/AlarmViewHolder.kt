package com.quirkyalarm.screens.home.holder

import android.content.Context
import android.text.format.DateFormat
import android.view.View
import android.widget.CompoundButton
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.model.AlarmData
import kotlinx.android.synthetic.main.item_alarm.view.*
import java.text.DateFormatSymbols

class AlarmViewHolder(
    view: View, var context: Context, private var alarmListener: AlarmListener
) : RecyclerView.ViewHolder(view), CompoundButton.OnCheckedChangeListener {

    private val mAlarmTime = view.alarm_time
    private val mAlarmRepeat = view.alarm_repeat
    private val mAlarmLabel = view.alarm_label
    private val mAlarmSwitch = view.alarm_switch
    private val mAlarmCount = view.alarm_count
    private lateinit var alarmData: AlarmData

    init {
        itemView.setOnClickListener {
            alarmListener.onAlarmItemClick(
                absoluteAdapterPosition,
                alarmData.alarmTime.hour,
                alarmData.alarmTime.minute
            )
        }
        mAlarmSwitch.setOnCheckedChangeListener(this)
    }

    fun bind(alarmModel: AlarmData) {
        alarmData = alarmModel
        // Below line code is only for testing purpose
        // mAlarmCount.text = context.getText(R.string.alarm_count).toString().plus(" ").plus(alarmModel.alarmCount)
        if (DateFormat.is24HourFormat(context)) {
            mAlarmTime.text = context.resources.getString(
                R.string.time_24hour,
                alarmData.alarmTime.hour,
                alarmData.alarmTime.minute
            )
        } else {
            val amPm = if (alarmData.alarmTime.hour < 12) "AM" else "PM"
            val alarmHour: Int = if (alarmData.alarmTime.hour > 0 && alarmData.alarmTime
                    .hour <= 12
            ) {
                alarmData.alarmTime.hour
            } else if (alarmData.alarmTime.hour > 12 && alarmData.alarmTime
                    .hour <= 23
            ) {
                alarmData.alarmTime.hour - 12
            } else {
                alarmData.alarmTime.hour + 12
            }
            mAlarmTime.text = context.resources.getString(
                R.string.time_12hour, alarmHour,
                alarmData.alarmTime.minute, amPm
            )
        }
        mAlarmSwitch.isChecked = alarmModel.isSwitchedOn
        mAlarmLabel.text = alarmModel.alarmMessage
        if (alarmModel.isRepeatOn) {
            val str = StringBuilder()
            alarmData.repeatDays?.let { repeatList ->
                // If all the days are selected, then display EveryDay
                if (repeatList.size == 7) {
                    str.append("Everyday")
                } else {
                    for (i in 0 until repeatList.size) {
                        val day =
                            if (alarmData.repeatDays!![i] + 1 > 7) 1 else alarmData.repeatDays!![i] + 1
                        str.append(DateFormatSymbols().shortWeekdays[day].substring(0, 2))
                        if (i < alarmData.repeatDays!!.size - 1) {
                            str.append(" ")
                        }
                    }
                }
                mAlarmRepeat.text = str.toString()
            }
        }
    }

    override fun onCheckedChanged(p0: CompoundButton?, p1: Boolean) {
        if (p0?.isPressed as Boolean) {
            alarmData.isSwitchedOn = p1
            alarmListener.onAlarmToggle(alarmData, p1)
        }
    }
}