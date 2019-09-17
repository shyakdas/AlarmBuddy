package com.quirkyalarm.utils

import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentStatePagerAdapter
import com.quirkyalarm.difficulty.DifficultyFragment
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel

class DifficultyLabelPagerAdapter(
    fm: FragmentManager,
    private var mNumOfTabs: Int,
    private var list: ArrayList<DifficultyModel>,
    private var themeModel: ThemeModel
) :

    FragmentStatePagerAdapter(fm) {


    override fun getItem(position: Int): Fragment {
        return DifficultyFragment.newInstance(position, list,themeModel)
    }

    override fun getCount(): Int {
        return mNumOfTabs
    }
}