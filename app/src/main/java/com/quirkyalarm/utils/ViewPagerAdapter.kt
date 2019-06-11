package com.quirkyalarm.utils

import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentStatePagerAdapter
import com.quirkyalarm.theme.MyPagerFragment

class ViewPagerAdapter(fm: FragmentManager, private var mNumOfTabs: Int) : FragmentStatePagerAdapter(fm) {


    override fun getItem(position: Int): Fragment {
        return MyPagerFragment.newInstance(position)
    }

    override fun getCount(): Int {
        return mNumOfTabs
    }
}