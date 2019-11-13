package com.quirkyalarm.theme

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.model.ThemeItemModel
import kotlinx.android.synthetic.main.item_theme.view.*

class ThemeItemAdapter(
    private val mRepeatList: ArrayList<ThemeItemModel>
) : RecyclerView.Adapter<ThemeItemAdapter.ThemeViewHolder>() {

    private lateinit var mContext: Context

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): ThemeViewHolder {
        mContext = parent.context
        return ThemeViewHolder(
            LayoutInflater.from(mContext).inflate(
                R.layout.item_theme,
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mRepeatList.size
    }

    override fun onBindViewHolder(holder: ThemeViewHolder, position: Int) {
        holder.bind(position)
    }

    inner class ThemeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val mThemeImage: ImageView = view.theme_image

        fun bind(position: Int) {
            Glide.with(mContext).asGif().load(mRepeatList[position].themeResourceID)
                .into(mThemeImage)
        }
    }
}