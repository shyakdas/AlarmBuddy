package com.quirkyalarm.home

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmItemModel
import kotlinx.android.synthetic.main.item_alarm.view.*

class AlarmAdapter(
    val mAlarmList: ArrayList<AlarmItemModel>,
    private val context: Context,
    var itemClickListener: ItemClickListener
) :
    RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmViewHolder {
        return AlarmViewHolder(LayoutInflater.from(context).inflate(R.layout.item_alarm, parent, false))
    }

    override fun getItemCount(): Int {
        return mAlarmList.size
    }

    override fun onBindViewHolder(holder: AlarmViewHolder, position: Int) {
        holder.bind(position)
    }

    inner class AlarmViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val mAlarmTime = view.alarm_time!!
        private val mAlarmRepeat = view.alarm_repeat!!
        private val mAlarmLabel = view.alarm_label
        private val mAlarmStatus = view.alarm_switch

        init {
            itemView.setOnClickListener {
                itemClickListener.onItemClick(adapterPosition)
            }
        }

        fun bind(position: Int) {
            mAlarmTime.text = mAlarmList[position].mAlarmTime
            mAlarmRepeat.text = mAlarmList[position].mAlarmRepeatDays
            mAlarmLabel.text = mAlarmList[position].mAlarmLabel
            mAlarmStatus.isChecked = mAlarmList[position].mAlarmStatus == true
        }
    }
}