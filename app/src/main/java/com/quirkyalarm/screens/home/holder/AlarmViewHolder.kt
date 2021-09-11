package com.quirkyalarm.screens.home.holder

import android.content.Context
import android.view.View
import android.widget.CompoundButton
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmData
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.ConverterUtils
import kotlinx.android.synthetic.main.item_alarm.view.*

class AlarmViewHolder(
    view: View, var context: Context, var itemClickListener: ItemClickListener,
    private var alarmListener: AlarmListener
) : RecyclerView.ViewHolder(view),
    CompoundButton.OnCheckedChangeListener {

    private val mAlarmTime = view.alarm_time
    private val mAlarmRepeat = view.alarm_repeat
    private val mAlarmLabel = view.alarm_label
    private val mAlarmSwitch = view.alarm_switch
    private lateinit var repeatList: ArrayList<RepeatModel>
    private var converterUtils: ConverterUtils = ConverterUtils()
    private var selectedList: ArrayList<String> = ArrayList()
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
//        mAlarmLabel.text = alarmModel.mAlarmLabel
//        mAlarmSwitch.isChecked = alarmModel.mAlarmStatus
//        repeatList =
//            converterUtils.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>
//        repeatList.forEach {
//            if (it.isSelected) {
//                selectedList.add(it.days[0].toString())
//            }
//        }
//        if (selectedList.size == 7) {
//            mAlarmRepeat.text = context.getString(R.string.every_day)
//        } else {
//            mAlarmRepeat.text = android.text.TextUtils.join(", ", selectedList)
//        }
//        selectedList.clear()
    }

    override fun onCheckedChanged(p0: CompoundButton?, p1: Boolean) {
//        if (p0?.isPressed as Boolean) {
//            alarmData.mAlarmStatus = p1
//            alarmListener.onAlarmToogle(alarmData, p1)
//        }
    }
}