package com.quirkyalarm.adapter.notification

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
import com.quirkyalarm.viewholder.notification.NotificationItemViewHolder

class NotificationAdapter(
    var mList: ArrayList<ThemeItemModel>,
    var listener: ItemClickListener,
    private var itemHeight: Int,
    private var itemWidth: Int,
    private var mContext: Context
) :
    RecyclerView.Adapter<NotificationItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationItemViewHolder {
        when (viewType) {
            LABEL_LOW -> return NotificationItemViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
                , listener
                , mContext,
                itemHeight, itemWidth
            )

            LABEL_MEDIUM -> return NotificationItemViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_medium,
                    parent,
                    false
                )
                , listener
                , mContext,
                itemHeight, itemWidth
            )

            LABEL_HIGH -> return NotificationItemViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_hard,
                    parent,
                    false
                )
                , listener
                , mContext,
                itemHeight, itemWidth
            )

            else -> return NotificationItemViewHolder(
                LayoutInflater.from(mContext).inflate(
                    R.layout.item_difficulty_low,
                    parent,
                    false
                )
                , listener
                , mContext,
                itemHeight, itemWidth
            )
        }
    }

    override fun onBindViewHolder(holder: NotificationItemViewHolder, position: Int) {
        holder.bind(mList[position], mContext)
    }

    override fun getItemCount(): Int {
        return mList.size
    }
}