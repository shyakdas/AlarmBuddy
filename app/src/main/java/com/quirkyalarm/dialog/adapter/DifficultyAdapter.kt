package com.quirkyalarm.dialog.adapter

import android.content.Context
import android.support.v4.content.ContextCompat
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.DifficultyModel
import kotlinx.android.synthetic.main.item_difficulty.view.*

class DifficultyAdapter(var mDifficultyList: ArrayList<DifficultyModel>, var listener: ItemClickListener) :
    RecyclerView.Adapter<DifficultyAdapter.DifficultyViewHolder>() {

    private lateinit var mContext: Context

    override fun onCreateViewHolder(parent: ViewGroup, p: Int): DifficultyViewHolder {
        mContext = parent.context
        return DifficultyViewHolder(LayoutInflater.from(mContext).inflate(R.layout.item_difficulty, parent, false))
    }

    override fun getItemCount(): Int {
        return mDifficultyList.size
    }

    override fun onBindViewHolder(holder: DifficultyViewHolder, postion: Int) {
        holder.bind(postion)
    }

    inner class DifficultyViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val mDifficultyLabel = view.difficulty_label

        init {
            itemView.setOnClickListener {
                listener.onItemClick(adapterPosition)
            }
        }

        fun bind(position: Int) {
            if (mDifficultyList[position].isSelected) {
                mDifficultyLabel.setBackgroundResource(R.drawable.drawable_text_rectange_black)
                mDifficultyLabel.setTextColor(ContextCompat.getColor(mContext, R.color.colorPrimary))
            } else {
                mDifficultyLabel.setBackgroundResource(R.drawable.drawable_text_rectange_white)
                mDifficultyLabel.setTextColor(ContextCompat.getColor(mContext, R.color.colorAccent))
            }
            mDifficultyLabel.text = mDifficultyList[position].difficultyLabel
        }
    }
}