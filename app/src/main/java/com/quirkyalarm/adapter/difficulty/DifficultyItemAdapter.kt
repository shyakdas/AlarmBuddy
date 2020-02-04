package com.quirkyalarm.adapter.difficulty

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_HIGH
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_MEDIUM
import com.quirkyalarm.viewholder.theme.BaseThemeViewHolder

open class DifficultyItemAdapter(
    open val mList: ArrayList<ThemeItemModel>,
    listener: ItemClickListener,
    itemHeight: Int,
    itemWidth: Int
) :
    RecyclerView.Adapter<BaseThemeViewHolder>() {

    private lateinit var mContext: Context
    open var itemClickListener: ItemClickListener = listener
    open var itemHeight: Int = itemHeight
    open var itemWidth: Int = itemWidth

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseThemeViewHolder {
        mContext = parent.context
        when (viewType) {
            LABEL_LOW -> return BaseThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
                , itemClickListener, itemHeight,itemWidth
            )

            LABEL_MEDIUM -> return BaseThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_medium,
                    parent,
                    false
                )
                , itemClickListener, itemHeight,itemWidth
            )

            LABEL_HIGH -> return BaseThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_hard,
                    parent,
                    false
                )
                , itemClickListener, itemHeight,itemWidth
            )

            else -> return BaseThemeViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
                , itemClickListener, itemHeight,itemWidth
            )
        }
    }

    override fun getItemCount(): Int {
        return mList.size
    }

    override fun onBindViewHolder(holder: BaseThemeViewHolder, position: Int) {
        holder.bind(mList[position], mContext)
    }

    override fun getItemViewType(position: Int): Int {
        return when (mList.size) {
            9 -> {
                LABEL_LOW
            }
            16 -> LABEL_MEDIUM
            else -> LABEL_HIGH
        }
    }
}