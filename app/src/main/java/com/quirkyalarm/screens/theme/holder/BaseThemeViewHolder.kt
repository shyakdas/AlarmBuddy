package com.quirkyalarm.screens.theme.holder

import android.content.Context
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.widget.QAImageView
import com.quirkyalarm.widget.imageutil.QAImageUtil
import kotlinx.android.synthetic.main.item_theme.view.*

open class BaseThemeViewHolder(
    view: View,
    itemClickListener: ItemClickListener,
    itemHeight: Int,
    itemWidth: Int
) :
    RecyclerView.ViewHolder(view) {
    open val mThemeImage: QAImageView = view.theme_image
    open lateinit var themeModel: ThemeItemModel
    open lateinit var context: Context
    var item: ConstraintLayout = view.item

    init {
        item.theme_image.layoutParams.height = itemHeight
        item.theme_image.layoutParams.width = itemWidth
        itemView.setOnClickListener {
            itemClickListener.onItemClick(adapterPosition)
        }
    }

    fun bind(themeItemModel: ThemeItemModel, mContext: Context) {
        context = mContext
        themeModel = themeItemModel
        QAImageUtil.loadGif(mThemeImage, themeItemModel.themeResourceID, null)
    }
}