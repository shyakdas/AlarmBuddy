package com.quirkyalarm.screens.notification.holder

import android.content.Context
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.utils.QuirkyAlarmUtils
import kotlinx.android.synthetic.main.item_theme.view.*

class NotificationItemViewHolder(
    view: View,
    itemClickListener: ItemClickListener,
    var context: Context,
    itemHeight: Int,
    itemWidth: Int
) :
    RecyclerView.ViewHolder(view) {
    private val mThemeImage: ImageView = view.theme_image
    private lateinit var themeModel: ThemeItemModel
    private val anim = AnimationUtils.loadAnimation(context, R.anim.shake)

    init {
        view.item.theme_image.layoutParams.height = itemHeight
        view.item.theme_image.layoutParams.width = itemWidth
        itemView.setOnClickListener {
            if (!themeModel.isActiveTheme) {
                itemView.startAnimation(anim)
                QuirkyAlarmUtils.getInstance().onVibration(context)
            }
            itemClickListener.onItemClick(adapterPosition)
        }
    }

    fun bind(themeItemModel: ThemeItemModel, mContext: Context) {
        context = mContext
        themeModel = themeItemModel
        Glide.with(mContext).asGif().load(themeItemModel.themeResourceID).diskCacheStrategy(
            DiskCacheStrategy.NONE
        )
            .into(mThemeImage)
    }
}