package com.quirkyalarm.difficulty

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_HIGH
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_MEDIUM
import kotlinx.android.synthetic.main.item_theme.view.*

class DifficultyItemAdapter(
    private val mRepeatList: ArrayList<ThemeItemModel>, listener: ItemClickListener
) :
    RecyclerView.Adapter<DifficultyItemAdapter.ThemeViewHolder>() {

    private lateinit var mContext: Context
    private var itemClickListener: ItemClickListener = listener

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThemeViewHolder {
        mContext = parent.context
        when (viewType) {
            LABEL_LOW -> return ThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
            )

            LABEL_MEDIUM -> return ThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_medium,
                    parent,
                    false
                )
            )

            LABEL_HIGH -> return ThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_hard,
                    parent,
                    false
                )
            )

            else -> return ThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
            )
        }
    }

    override fun getItemCount(): Int {
        return mRepeatList.size
    }

    override fun onBindViewHolder(holder: ThemeViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemViewType(position: Int): Int {
        if (mRepeatList.size == 15) {
            return LABEL_LOW
        } else if (mRepeatList.size == 20)
            return LABEL_MEDIUM
        else
            return LABEL_HIGH
    }

    inner class ThemeViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val mThemeImage: ImageView = view.theme_image

        init {
            itemView.setOnClickListener {
                itemClickListener.onItemClick(adapterPosition)
            }
        }

        fun bind(position: Int) {
            Glide.with(mContext).asGif().load(mRepeatList[position].themeResourceID)
                .into(mThemeImage)
        }
    }
}