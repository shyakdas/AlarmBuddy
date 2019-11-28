package com.quirkyalarm.dialog.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.listener.OnSnoozeListener
import com.quirkyalarm.model.SnoozeModel
import kotlinx.android.synthetic.main.item_smooze.view.*

class SnoozeAdapter(val mSnoozeList: ArrayList<SnoozeModel>, val listener: OnSnoozeListener) :
    RecyclerView.Adapter<SnoozeAdapter.SnoozeViewHolder>() {
    private lateinit var mContext: Context

    override fun onCreateViewHolder(parent: ViewGroup, p1: Int): SnoozeViewHolder {
        mContext = parent.context
        return SnoozeViewHolder(
            LayoutInflater.from(mContext).inflate(
                R.layout.item_smooze,
                parent,
                false
            )
        )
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
                listener.onSnoozeClick(adapterPosition)
                if (mSnoozeList[adapterPosition].isSelected) {
                    onDeSelected()
                } else {
                    onSelected()
                }
            }
        }

        private fun onSelected() {
            updateList(false)
            mSnoozeList[adapterPosition].isSelected = true
            listener.onSnoozeClick(adapterPosition)
            mSnoozeTime.setBackgroundResource(R.drawable.background_text_rectangle_black)
            mSnoozeTime.setTextColor(ContextCompat.getColor(mContext, R.color.colorPrimary))
            notifyDataSetChanged()
        }

        private fun onDeSelected() {
            updateList(false)
            mSnoozeList[adapterPosition].isSelected = true
            listener.onSnoozeClick(adapterPosition)
            mSnoozeTime.setBackgroundResource(R.drawable.background_text_rectange_white)
            mSnoozeTime.setTextColor(ContextCompat.getColor(mContext, R.color.colorAccent))
            notifyDataSetChanged()
        }

        private fun updateList(selectionStatus: Boolean) {
            for (i in 0 until mSnoozeList.size) {
                mSnoozeList[i].isSelected = selectionStatus
            }
        }

        fun bind(position: Int) {
            if (mSnoozeList[position].isSelected) {
                mSnoozeTime.setBackgroundResource(R.drawable.background_text_rectangle_black)
                mSnoozeTime.setTextColor(ContextCompat.getColor(mContext, R.color.colorPrimary))
            } else {
                mSnoozeTime.setBackgroundResource(R.drawable.background_text_rectange_white)
                mSnoozeTime.setTextColor(ContextCompat.getColor(mContext, R.color.black))
            }
            mSnoozeTime.text = mSnoozeList[position].snoozeTime.toString().plus(" min")
        }
    }
}