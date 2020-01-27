package com.quirkyalarm.base

import android.content.Context
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import kotlinx.android.synthetic.main.item_difficulty_low.view.*
import kotlinx.android.synthetic.main.item_theme.view.theme_image


open class BaseThemeViewHolder(view: View, itemClickListener: ItemClickListener, itemHeight: Int) :
    RecyclerView.ViewHolder(view) {
    open val mThemeImage: ImageView = view.theme_image
    open lateinit var themeModel: ThemeItemModel
    open lateinit var context: Context
    var item: ConstraintLayout = view.item

    init {
        item.layoutParams.height = itemHeight
        itemView.setOnClickListener {
            val anim = AnimationUtils.loadAnimation(context, R.anim.shake)
            itemView.startAnimation(anim)
            itemClickListener.onItemClick(adapterPosition)
        }
    }

    fun bind(themeItemModel: ThemeItemModel, mContext: Context) {
        context = mContext
        themeModel = themeItemModel
        Glide.with(mContext).asGif().load(themeItemModel.themeResourceID)
            .into(mThemeImage)
    }
}