package com.quirkyalarm.notification

import android.content.Context
import android.os.Handler
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import kotlinx.android.synthetic.main.item_difficulty_low.view.*

class NotificationItemViewHolder(
    view: View,
    itemClickListener: ItemClickListener,
    var context: Context,
    itemHeight: Int
) :
    RecyclerView.ViewHolder(view) {
    private val mThemeImage: ImageView = view.theme_image
    private lateinit var themeModel: ThemeItemModel
    val anim = AnimationUtils.loadAnimation(context, R.anim.shake)

    init {
        view.item.layoutParams.height = itemHeight

        itemView.setOnClickListener {
            itemView.startAnimation(anim)
            Handler().postDelayed({
                itemClickListener.onItemClick(adapterPosition)
            }, 1000)
        }
    }

    fun bind(themeItemModel: ThemeItemModel, mContext: Context) {
        context = mContext
        themeModel = themeItemModel
        Glide.with(mContext).asGif().load(themeItemModel.themeResourceID)
            .into(mThemeImage)
    }
}