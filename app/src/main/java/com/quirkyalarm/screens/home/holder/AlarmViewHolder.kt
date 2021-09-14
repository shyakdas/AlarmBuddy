package com.quirkyalarm.screens.home.holder

import android.content.Context
import android.view.View
import android.widget.CompoundButton
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmData
import kotlinx.android.synthetic.main.item_alarm.view.*
import java.text.DateFormatSymbols

class AlarmViewHolder(
    view: View, var context: Context, var itemClickListener: ItemClickListener,
    private var alarmListener: AlarmListener
) : RecyclerView.ViewHolder(view),
    CompoundButton.OnCheckedChangeListener {

    private val mAlarmTime = view.alarm_time
    private val mAlarmRepeat = view.alarm_repeat
    private val mAlarmLabel = view.alarm_label
    private val mAlarmSwitch = view.alarm_switch
    private lateinit var alarmData: AlarmData

    init {
        itemView.setOnClickListener {
            itemClickListener.onItemClick(adapterPosition)
        }
        mAlarmSwitch.setOnCheckedChangeListener(this)
    }

    fun bind(alarmModel: AlarmData) {
        alarmData = alarmModel
        mAlarmTime.text =
            alarmModel.alarmTime.hour.toString().plus(":").plus(alarmModel.alarmTime.minute)
        mAlarmSwitch.isChecked = alarmModel.isSwitchedOn
        mAlarmLabel.text = alarmModel.alarmMessage
        if (alarmModel.isRepeatOn) {
            val str = StringBuilder()
            for (i in 0 until
                    alarmData.repeatDays!!.size) {
                val day =
                    if (alarmData.repeatDays!![i] + 1 > 7) 1 else alarmData.repeatDays!![i] + 1
                str.append(DateFormatSymbols().shortWeekdays[day].substring(0, 2))
                if (i < alarmData.repeatDays!!.size - 1) {
                    str.append(" ")
                }
            }
            mAlarmRepeat.text = str.toString()
        }
    }

    override fun onCheckedChanged(p0: CompoundButton?, p1: Boolean) {
        if (p0?.isPressed as Boolean) {
            alarmData.isSwitchedOn = p1
            alarmListener.onAlarmToggle(alarmData, p1)
        }
    }
}