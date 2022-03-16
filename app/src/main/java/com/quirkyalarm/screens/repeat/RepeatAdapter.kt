package com.quirkyalarm.screens.repeat

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.RepeatModel
import kotlinx.android.synthetic.main.item_repeat_days.view.*

class RepeatAdapter(
    var itemWidth: Int,
    val mRepeatList: ArrayList<RepeatModel>,
    val listener: ItemClickListener
) :
    RecyclerView.Adapter<RepeatAdapter.RepeatViewHolder>() {

    private lateinit var mContext: Context

    override fun onCreateViewHolder(parent: ViewGroup, p1: Int): RepeatViewHolder {
        mContext = parent.context
        return RepeatViewHolder(
            LayoutInflater.from(mContext).inflate(
                R.layout.item_repeat_days,
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mRepeatList.size
    }

    override fun onBindViewHolder(holder: RepeatViewHolder, position: Int) {
        holder.bind(position)
    }

    inner class RepeatViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val mRepeatDay = view.repeat_days

        init {
            view.repeatLayout.repeat_days.layoutParams.width = itemWidth
            view.repeatLayout.repeat_days.layoutParams.height = itemWidth

            itemView.setOnClickListener {
                listener.onItemClick(absoluteAdapterPosition)
                if (mRepeatList[absoluteAdapterPosition].isSelected) {
                    onSelected()
                } else {
                    onDeSelected()
                }
            }
        }

        private fun onSelected() {
            mRepeatDay.setBackgroundResource(R.drawable.background_text_circle_black)
            mRepeatDay.setTextColor(ContextCompat.getColor(mContext, R.color.colorPrimary))
        }

        private fun onDeSelected() {
            mRepeatDay.setBackgroundResource(R.drawable.background_text_circle_white)
            mRepeatDay.setTextColor(ContextCompat.getColor(mContext, R.color.text_color))
        }

        fun bind(position: Int) {
            if (mRepeatList[position].isSelected) {
                mRepeatDay.setBackgroundResource(R.drawable.background_text_circle_black)
                mRepeatDay.setTextColor(ContextCompat.getColor(mContext, R.color.colorPrimary))
            } else {
                mRepeatDay.setBackgroundResource(R.drawable.background_text_circle_white)
                mRepeatDay.setTextColor(ContextCompat.getColor(mContext, R.color.text_color))
            }
            mRepeatDay.text = mRepeatList[position].days[0].toString()
        }
    }
}