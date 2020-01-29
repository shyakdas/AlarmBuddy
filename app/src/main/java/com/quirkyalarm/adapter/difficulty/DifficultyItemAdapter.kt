package com.quirkyalarm.adapter.difficulty

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.viewholder.theme.BaseThemeViewHolder
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_HIGH
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_MEDIUM

open class DifficultyItemAdapter(
    open val mRepeatList: ArrayList<ThemeItemModel>,
    listener: ItemClickListener,
    itemHieght: Int
) :
    RecyclerView.Adapter<BaseThemeViewHolder>() {

    private lateinit var mContext: Context
    open var itemClickListener: ItemClickListener = listener
    open var item: Int = itemHieght

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseThemeViewHolder {
        mContext = parent.context
        when (viewType) {
            LABEL_LOW -> return BaseThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
                , itemClickListener, item
            )

            LABEL_MEDIUM -> return BaseThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_medium,
                    parent,
                    false
                )
                , itemClickListener, item
            )

            LABEL_HIGH -> return BaseThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_hard,
                    parent,
                    false
                )
                , itemClickListener, item
            )

            else -> return BaseThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
                , itemClickListener, item
            )
        }
    }

    override fun getItemCount(): Int {
        return mRepeatList.size
    }

    override fun onBindViewHolder(holder: BaseThemeViewHolder, position: Int) {
        holder.bind(mRepeatList[position], mContext)
    }

    override fun getItemViewType(position: Int): Int {
        return when (mRepeatList.size) {
            9 -> {
                LABEL_LOW
            }
            16 -> LABEL_MEDIUM
            else -> LABEL_HIGH
        }
    }
}