package com.quirkyalarm.dialog.adapter

import android.content.Context
import android.support.v4.content.ContextCompat
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.SnoozeModel
import kotlinx.android.synthetic.main.item_smooze.view.*

class SnoozeAdapter(val mSnoozeList: ArrayList<SnoozeModel>, val listener: ItemClickListener) :
    RecyclerView.Adapter<SnoozeAdapter.SnoozeViewHolder>() {

    private lateinit var mContext: Context

    override fun onCreateViewHolder(parent: ViewGroup, p1: Int): SnoozeViewHolder {
        mContext = parent.context
        return SnoozeViewHolder(LayoutInflater.from(mContext).inflate(R.layout.item_smooze, parent, false))
    }

    override fun getItemCount(): Int {
        return mSnoozeList.size
    }

    override fun onBindViewHolder(holder: SnoozeViewHolder, position: Int) {
        holder.bind(position)
    }

    inner class SnoozeViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val mSnoozeTime = view.snooze_time

        init {
            itemView.setOnClickListener {
                listener.onItemClick(adapterPosition)
            }
        }

        fun bind(position: Int) {
            if (mSnoozeList[position].isSelected) {
                mSnoozeTime.setBackgroundResource(R.drawable.drawable_text_rectange_black)
                mSnoozeTime.setTextColor(ContextCompat.getColor(mContext, R.color.colorPrimary))
            } else {
                mSnoozeTime.setBackgroundResource(R.drawable.drawable_text_rectange_white)
                mSnoozeTime.setTextColor(ContextCompat.getColor(mContext, R.color.colorAccent))
            }
            mSnoozeTime.text = mSnoozeList[position].snoozeTime
        }
    }
}