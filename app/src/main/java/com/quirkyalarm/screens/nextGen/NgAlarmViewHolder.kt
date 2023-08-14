package com.quirkyalarm.screens.nextGen

import android.content.Context
import android.view.View
import android.widget.CompoundButton
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.model.AlarmData

/**
 * ViewHolder for managing alarm item views in the RecyclerView.
 *
 * @param view The view representing an alarm item.
 * @param context The context of the application.
 * @param alarmListener The listener for alarm item interactions.
 */
class NgAlarmViewHolder(view: View, var context: Context, private var alarmListener: AlarmListener) : RecyclerView.ViewHolder(view), CompoundButton.OnCheckedChangeListener  {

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
     *
     * @param alarmModel The AlarmData model to bind.
     */
    fun bind(alarmModel: AlarmData) {

    }
}