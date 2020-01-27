package com.quirkyalarm.notification

import android.content.Context
import android.view.View
import android.view.animation.AnimationUtils
import com.quirkyalarm.R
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
            val anim = AnimationUtils.loadAnimation(context, R.anim.shake)
            itemView.startAnimation(anim)
            itemClickListener.onItemClick(adapterPosition)
        }
    }
}