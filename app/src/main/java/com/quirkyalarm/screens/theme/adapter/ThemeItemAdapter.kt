package com.quirkyalarm.screens.theme.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.screens.theme.holder.BaseThemeViewHolder

class ThemeItemAdapter(
    private val itemClickListener: ItemClickListener,
    private val mListData: ArrayList<ThemeItemModel>,
    private val itemHeight: Int,
    private val itemWidth: Int
) : RecyclerView.Adapter<BaseThemeViewHolder>() {
    private lateinit var mContext: Context

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): BaseThemeViewHolder {
        mContext = parent.context
        return BaseThemeViewHolder(
            LayoutInflater.from(mContext).inflate(
                R.layout.item_theme,
                parent,
                false
            )
            , itemClickListener, itemHeight, itemWidth
        )
    }

    override fun getItemCount(): Int {
        return mListData.size
    }

    override fun onBindViewHolder(holder: BaseThemeViewHolder, position: Int) {
        holder.bind(mListData[position], mContext)
    }
}