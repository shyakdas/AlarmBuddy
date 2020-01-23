package com.quirkyalarm.base

import android.animation.ObjectAnimator
import android.content.Context
import android.view.View
import android.view.View.TRANSLATION_X
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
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
            val animatorX = ObjectAnimator.ofFloat(itemView, TRANSLATION_X, 60f)
            animatorX.duration = 10 * 2
            animatorX.start()

            val animatorY = ObjectAnimator.ofFloat(itemView, TRANSLATION_X, -60f)
            animatorY.duration = 10 * 2
            animatorY.start()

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