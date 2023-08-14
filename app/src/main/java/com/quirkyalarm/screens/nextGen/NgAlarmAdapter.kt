package com.quirkyalarm.screens.nextGen

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.listener.AlarmListener

/**
 * Adapter for managing alarm items in a RecyclerView.
 *
 * @param context The context of the application.
 * @param alarmListener The listener for alarm item interactions.
 */
class NgAlarmAdapter(private val context: Context, var alarmListener: AlarmListener) :  RecyclerView.Adapter<NgAlarmViewHolder>() {

    /**
     * Creates and returns a ViewHolder for an alarm item in the RecyclerView.
     *
     * @param parent The parent ViewGroup.
     * @param viewType The type of the view.
     * @return An instance of NgAlarmViewHolder for managing alarm item views.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NgAlarmViewHolder {
        return NgAlarmViewHolder(LayoutInflater.from(context).inflate(R.layout.ng_item_alarm, parent, false), context, alarmListener)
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

    }
}