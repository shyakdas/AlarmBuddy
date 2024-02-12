package com.quirkyalarm.screens.nextGen.setting.otheroption

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.databinding.NgItemSnoozeBinding

/**
 * Adapter for managing items in the NgSnoozeRecyclerView.
 */
class NgSnoozeAdapter : RecyclerView.Adapter<NgSnoozeViewHolder>() {

    /**
     * Creates and returns a new instance of NgSnoozeViewHolder.
     *
     * @param parent The parent ViewGroup in which the new View will be added after it is bound to an adapter position.
     * @param viewType The view type of the new View.
     * @return A new instance of NgSnoozeViewHolder.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NgSnoozeViewHolder {
        val binding = NgItemSnoozeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NgSnoozeViewHolder(binding)
    }

    /**
     * Returns the total number of items in the data set.
     *
     * @return The total number of items.
     */
    override fun getItemCount(): Int {
        return 3
    }

    /**
     * Binds data to the specified ViewHolder at the given position.
     *
     * @param holder The ViewHolder to bind data to.
     * @param position The position of the item in the data set.
     */
    override fun onBindViewHolder(holder: NgSnoozeViewHolder, position: Int) {
        holder.onBind()
    }
}