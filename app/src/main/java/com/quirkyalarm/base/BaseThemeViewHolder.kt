package com.quirkyalarm.base

import android.content.Context
import android.view.View
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import kotlinx.android.synthetic.main.item_theme.view.*

open class BaseThemeViewHolder(view: View, itemClickListener: ItemClickListener) :
    RecyclerView.ViewHolder(view) {
    open val mThemeImage: ImageView = view.theme_image
    open lateinit var themeModel: ThemeItemModel
    open lateinit var context: Context

    init {
        itemView.setOnClickListener {
            itemClickListener.onItemClick(adapterPosition)
        }
    }

    fun bind(themeItemModel: ThemeItemModel, mContext: Context) {
        context=mContext
        themeModel = themeItemModel
        Glide.with(mContext).asGif().load(themeItemModel.themeResourceID)
            .into(mThemeImage)
    }
}