package com.quirkyalarm.screens.nextGen.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.databinding.NgItemAlarmBinding
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.screens.nextGen.home.NgAlarmViewHolder

/**
 * Adapter for managing alarm items in a RecyclerView.
 *
 * @param alarmListener The listener for alarm item interactions.
 */
class NgAlarmAdapter(var alarmListener: AlarmListener) : RecyclerView.Adapter<NgAlarmViewHolder>() {

    /**
     * Creates and returns a ViewHolder for an alarm item in the RecyclerView.
     *
     * @param parent The parent ViewGroup.
     * @param viewType The type of the view.
     * @return An instance of NgAlarmViewHolder for managing alarm item views.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NgAlarmViewHolder {
        val binding = NgItemAlarmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NgAlarmViewHolder(binding, parent.context, alarmListener)
    }

    /**
     * Returns the total number of items in the data set.
     *
     * @return The total number of items.
     */
    override fun getItemCount(): Int {
        return 20
    }

    /**
     * Binds the data to the specified ViewHolder at the given position.
     *
     * @param holder The ViewHolder to bind data to.
     * @param position The position of the item in the data set.
     */
    override fun onBindViewHolder(holder: NgAlarmViewHolder, position: Int) {
        holder.bind()
    }
}