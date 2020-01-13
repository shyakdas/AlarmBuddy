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
    itemHeight:Int
) :
    BaseThemeViewHolder(view, itemClickListener,itemHeight) {

    private val itemAnimation = AnimationUtils.loadAnimation(context, R.anim.shake)

    init {
        item.layoutParams.height = itemHeight
        itemView.setOnClickListener {
            if (themeModel.isActiveTheme) {
                stopAnimation()
            } else {
                showAnimation()
            }
            itemClickListener.onItemClick(adapterPosition)
        }
    }

    private fun showAnimation() {
        itemView.startAnimation(itemAnimation)
    }

    private fun stopAnimation() {
        itemView.clearAnimation()
    }
}