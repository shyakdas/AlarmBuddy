package com.quirkyalarm.screens.nextGen.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.databinding.NgItemAlarmRepeatBinding
import com.quirkyalarm.screens.nextGen.home.NgAlarmRepeatViewHolder

/**
 * Adapter for managing alarm repeat items in a RecyclerView.
 */
class NgAlarmRepeatAdapter :  RecyclerView.Adapter<NgAlarmRepeatViewHolder>() {

    /**
     * Creates and returns a ViewHolder for an alarm repeat item in the RecyclerView.
     *
     * @param parent The parent ViewGroup.
     * @param viewType The type of the view.
     * @return An instance of NgAlarmRepeatViewHolder for managing alarm repeat item views.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NgAlarmRepeatViewHolder {
        val binding = NgItemAlarmRepeatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NgAlarmRepeatViewHolder(binding.root, parent.context)
    }

    /**
     * Returns the total number of items in the data set.
     *
     * @return The total number of items.
     */
    override fun getItemCount(): Int {
        return 7
    }

    /**
     * Binds data to the specified ViewHolder at the given position.
     *
     * @param holder The ViewHolder to bind data to.
     * @param position The position of the item in the data set.
     */
    override fun onBindViewHolder(holder: NgAlarmRepeatViewHolder, position: Int) {
        // Implement the logic to bind data to the ViewHolder at the specified position
    }
}