package com.quirkyalarm.screens.nextGen.home

import android.content.Context
import android.widget.CompoundButton
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.databinding.NgItemAlarmBinding
import com.quirkyalarm.listener.AlarmListener

/**
 * ViewHolder for managing alarm item views in the RecyclerView.
 *
 * @param ngAlarmBinding The view representing an alarm item.
 * @param context The context of the application.
 * @param alarmListener The listener for alarm item interactions.
 */
class NgAlarmViewHolder(private val ngAlarmBinding: NgItemAlarmBinding, var context: Context, private var alarmListener: AlarmListener) : RecyclerView.ViewHolder(ngAlarmBinding.root), CompoundButton.OnCheckedChangeListener  {

    /**
     * Callback function triggered when the checked state of a CompoundButton (e.g., CheckBox) changes.
     *
     * @param p0 The CompoundButton whose state changed.
     * @param p1 The new checked state (true if checked, false if unchecked).
     */
    override fun onCheckedChanged(p0: CompoundButton?, p1: Boolean) {

    }

    /**
     * Binds alarm data to the ViewHolder's view.
     */
    fun bind() {
        ngAlarmBinding.alarmRepeatList.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        ngAlarmBinding.alarmRepeatList.adapter = NgAlarmRepeatAdapter()
    }
}