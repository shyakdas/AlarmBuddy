package com.quirkyalarm.adapter.theme

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.viewholder.theme.BaseThemeViewHolder
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel

class ThemeItemAdapter(
    private val itemClickListener: ItemClickListener,
    private val themeListData: ArrayList<ThemeItemModel>,
    private val itemHeight: Int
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
            , itemClickListener, itemHeight
        )
    }

    override fun getItemCount(): Int {
        return themeListData.size
    }

    override fun onBindViewHolder(holder: BaseThemeViewHolder, position: Int) {
        holder.bind(themeListData[position], mContext)
    }
}