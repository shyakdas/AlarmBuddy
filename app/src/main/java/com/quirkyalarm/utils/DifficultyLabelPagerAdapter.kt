package com.quirkyalarm.utils

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import com.quirkyalarm.screens.difficulty.fragment.DifficultyFragment
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel

/**
 * This is DifficultyLevelAdapter
 */
class DifficultyLabelPagerAdapter(
    fm: FragmentManager,
    private var mNumOfTabs: Int,
    private var list: ArrayList<DifficultyModel>,
    private var themeModel: ThemeModel
) : FragmentStatePagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {


    override fun getItem(position: Int): Fragment {
        return DifficultyFragment.newInstance(position, list, themeModel)
    }

    override fun getCount(): Int {
        return mNumOfTabs
    }
}