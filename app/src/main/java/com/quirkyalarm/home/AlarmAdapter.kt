package com.quirkyalarm.home

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.ConverterUtils
import kotlinx.android.synthetic.main.item_alarm.view.*

class AlarmAdapter(
    val mAlarmList: ArrayList<AlarmModel>,
    private val context: Context,
    var itemClickListener: ItemClickListener,
    var alarmListener: AlarmListener
) :
    RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder>() {
    private lateinit var repeatList: ArrayList<RepeatModel>
    private var converterUtils: ConverterUtils = ConverterUtils()
    private var selectedList: ArrayList<String> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmViewHolder {
        return AlarmViewHolder(
            LayoutInflater.from(context).inflate(
                R.layout.item_alarm,
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mAlarmList.size
    }

    override fun onBindViewHolder(holder: AlarmViewHolder, position: Int) {
        holder.bind(position)
    }

    inner class AlarmViewHolder(view: View) : RecyclerView.ViewHolder(view),
        CompoundButton.OnCheckedChangeListener {
        private val mAlarmTime = view.alarm_time
        private val mAlarmRepeat = view.alarm_repeat
        private val mAlarmLabel = view.alarm_label
        private val mAlarmSwitch = view.alarm_switch

        init {
            itemView.setOnClickListener {
                itemClickListener.onItemClick(adapterPosition)
            }
            mAlarmSwitch.setOnCheckedChangeListener(this)
        }

        fun bind(position: Int) {
            mAlarmTime.text = mAlarmList[position].mAlarmTime
            mAlarmLabel.text = mAlarmList[position].mAlarmLabel
            mAlarmSwitch.isChecked = mAlarmList[position].mAlarmStatus
            repeatList =
                converterUtils.jsonToRepeatItemList(mAlarmList[position].mAlarmRepeatDays) as ArrayList<RepeatModel>
            repeatList.forEach {
                if (it.isSelected) {
                    selectedList.add(it.days[0].toString())
                }
            }
            if (selectedList.size == 7) {
                mAlarmRepeat.text = context.getString(R.string.every_day)
            } else {
                mAlarmRepeat.text = android.text.TextUtils.join(", ", selectedList)
            }
            selectedList.clear()
        }

        override fun onCheckedChanged(p0: CompoundButton?, p1: Boolean) {
            if (p0?.isPressed as Boolean) {
                mAlarmList[adapterPosition].mAlarmStatus = p1
                alarmListener.onAlarmToogle(mAlarmList[adapterPosition])
            }
        }
    }
}