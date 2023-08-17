package com.quirkyalarm.screens.nextGen.setting.otheroption

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.databinding.NgItemRepeatBinding

/**
 * Adapter for managing items in the NgRepeatRecyclerView.
 */
class NgRepeatAdapter : RecyclerView.Adapter<NgRepeatViewHolder>() {

    /**
     * Creates and returns a new instance of NgRepeatViewHolder.
     *
     * @param parent The parent ViewGroup in which the new View will be added after it is bound to an adapter position.
     * @param viewType The view type of the new View.
     * @return A new instance of NgRepeatViewHolder.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NgRepeatViewHolder {
        val binding = NgItemRepeatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NgRepeatViewHolder(binding)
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
    override fun onBindViewHolder(holder: NgRepeatViewHolder, position: Int) {
        holder.bind()
    }
}