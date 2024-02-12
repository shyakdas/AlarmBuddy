package com.quirkyalarm.screens.nextGen.setting.gameoption

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.databinding.NgBuddyItemBinding

/**
 * RecyclerView Adapter class for managing the list of items in the Choose Buddy feature.
 */
class NgChooseBuddyAdapter : RecyclerView.Adapter<NgChooseBuddyViewHolder>() {

    /**
     * Creates and returns a new instance of NgChooseBuddyViewHolder, which holds the
     * layout and views for a single item in the RecyclerView.
     *
     * @param parent The parent ViewGroup in which the ViewHolder will be contained.
     * @param viewType The type of the view to be created. (Not used in this implementation.)
     * @return A new instance of NgChooseBuddyViewHolder with the associated layout and views.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NgChooseBuddyViewHolder {
        // Inflate the layout for a single item using the provided binding class.
        val biding = NgBuddyItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        // Create and return a new ViewHolder instance with the inflated layout.
        return NgChooseBuddyViewHolder(biding)
    }

    /**
     * Returns the total number of items in the data set.
     *
     * @return The total number of items available for display in the RecyclerView.
     */
    override fun getItemCount(): Int {
        return 4
    }

    /**
     * Binds the data at the specified position to the given ViewHolder.
     *
     * @param holder The ViewHolder to bind data to.
     * @param position The position of the item within the data source.
     */
    override fun onBindViewHolder(holder: NgChooseBuddyViewHolder, position: Int) {

    }
}