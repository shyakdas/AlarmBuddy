package com.quirkyalarm.screens.home.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.screens.home.holder.AlarmViewHolder

class AlarmAdapter(
    private val mAlarmList: ArrayList<AlarmModel>,
    private val context: Context,
    var itemClickListener: ItemClickListener,
    var alarmListener: AlarmListener
) :
    RecyclerView.Adapter<AlarmViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmViewHolder {
        return AlarmViewHolder(
            LayoutInflater.from(context).inflate(
                R.layout.item_alarm,
                parent,
                false
            ), context, itemClickListener, alarmListener
        )
    }

    override fun getItemCount(): Int {
        return mAlarmList.size
    }

    override fun onBindViewHolder(holder: AlarmViewHolder, position: Int) {
        holder.bind(mAlarmList[position])
    }
}