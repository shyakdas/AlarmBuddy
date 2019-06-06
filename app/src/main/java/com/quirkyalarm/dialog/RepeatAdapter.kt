package com.quirkyalarm.dialog

import android.content.Context
import android.support.v4.content.ContextCompat
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.RepeatModel
import kotlinx.android.synthetic.main.item_repeat_days.view.*

class RepeatAdapter(val context: Context, val mRepeatList: ArrayList<RepeatModel>, val listener: ItemClickListener) :
    RecyclerView.Adapter<RepeatAdapter.RepeatViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, p1: Int): RepeatViewHolder {
        return RepeatViewHolder(LayoutInflater.from(context).inflate(R.layout.item_repeat_days, parent, false))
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
            itemView.setOnClickListener {
                listener.onItemClick(adapterPosition)
            }
        }

        fun bind(position: Int) {
            if (mRepeatList[position].isSelected) {
                mRepeatDay.setBackgroundResource(R.drawable.drawable_text_circle_black)
                mRepeatDay.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary))
            } else {
                mRepeatDay.setBackgroundResource(R.drawable.drawable_text_circle_white)
                mRepeatDay.setTextColor(ContextCompat.getColor(context, R.color.colorAccent))
            }
            mRepeatDay.text = mRepeatList[position].days
        }
    }
}