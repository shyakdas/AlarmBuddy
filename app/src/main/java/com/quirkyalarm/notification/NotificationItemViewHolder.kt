package com.quirkyalarm.notification

import android.content.Context
import android.view.View
import com.quirkyalarm.base.BaseThemeViewHolder
import com.quirkyalarm.listener.ItemClickListener

class NotificationItemViewHolder(
    view: View,
    itemClickListener: ItemClickListener,
    context: Context,
    itemHeight: Int
) :
    BaseThemeViewHolder(view, itemClickListener, itemHeight) {

    init {
        item.layoutParams.height = itemHeight
        itemView.setOnClickListener {
            itemClickListener.onItemClick(adapterPosition)
        }
    }
}