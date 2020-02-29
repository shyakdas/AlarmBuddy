package com.quirkyalarm.viewholder.notification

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
import com.quirkyalarm.utils.QuirkyAlarmUtilsUtils
import kotlinx.android.synthetic.main.item_difficulty_low.view.*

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
        view.item.layoutParams.height = itemHeight
        view.item.layoutParams.width = itemWidth
        itemView.setOnClickListener {
            if (!themeModel.isActiveTheme) {
                itemView.startAnimation(anim)
                QuirkyAlarmUtilsUtils.getInstance().onVibration(context)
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