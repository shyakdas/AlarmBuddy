package com.quirkyalarm.screens.nextGen.setting.gameoption

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.databinding.NgPickGameItemBinding

/**
 * RecyclerView Adapter class for managing the list of pick able games in the Choose Your Buddy feature.
 */
class NgPickGameAdapter : RecyclerView.Adapter<NgPickGameViewHolder>() {

    /**
     * Called when RecyclerView needs a new NgPickGameViewHolder to represent an item.
     *
     * @param parent The ViewGroup into which the new View will be added after it's bound to an adapter position.
     * @param viewType The view type of the new View.
     * @return A new NgPickGameViewHolder that holds the View for displaying an item.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NgPickGameViewHolder {
        val binding = NgPickGameItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NgPickGameViewHolder(binding)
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
     * Binds the data at the specified position to the given NgPickGameViewHolder.
     *
     * @param holder The NgPickGameViewHolder to bind data to.
     * @param position The position of the item within the data set.
     */
    override fun onBindViewHolder(holder: NgPickGameViewHolder, position: Int) {
    }
}