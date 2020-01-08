package com.quirkyalarm.notification

import android.view.LayoutInflater
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.difficulty.DifficultyItemAdapter
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_HIGH
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_MEDIUM

class NotificationAdapter(
    mRepeatList: ArrayList<ThemeItemModel>,
    listener: ItemClickListener,
    private var itemHeight: Int
) :
    DifficultyItemAdapter(mRepeatList, listener, itemHeight) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationItemViewHolder {
        mContext = parent.context
        when (viewType) {
            LABEL_LOW -> return NotificationItemViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
                , itemClickListener
                , mContext,
                itemHeight
            )

            LABEL_MEDIUM -> return NotificationItemViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_medium,
                    parent,
                    false
                )
                , itemClickListener
                , mContext,
                itemHeight
            )

            LABEL_HIGH -> return NotificationItemViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_hard,
                    parent,
                    false
                )
                , itemClickListener
                , mContext,
                itemHeight
            )

            else -> return NotificationItemViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
                , itemClickListener
                , mContext,
                itemHeight
            )
        }
    }
}