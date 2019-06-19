package com.quirkyalarm.utils

import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentStatePagerAdapter
import com.quirkyalarm.model.GifTabModel
import com.quirkyalarm.theme.ThemeFragment

class ViewPagerAdapter(fm: FragmentManager, private var mNumOfTabs: Int, private var list: ArrayList<GifTabModel>) :
    FragmentStatePagerAdapter(fm) {


    override fun getItem(position: Int): Fragment {
        return ThemeFragment.newInstance(position, list)
    }

    override fun getCount(): Int {
        return mNumOfTabs
    }
}