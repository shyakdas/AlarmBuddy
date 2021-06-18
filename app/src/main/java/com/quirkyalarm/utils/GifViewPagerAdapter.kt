package com.quirkyalarm.utils

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.theme.fragment.ThemeFragment

class GifViewPagerAdapter(
    fm: FragmentManager,
    private var mNumOfTabs: Int,
    private var list: ArrayList<ThemeModel>
) :
    FragmentStatePagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {


    override fun getItem(position: Int): Fragment {
        return ThemeFragment.newInstance(position, list)
    }

    override fun getCount(): Int {
        return mNumOfTabs
    }
}