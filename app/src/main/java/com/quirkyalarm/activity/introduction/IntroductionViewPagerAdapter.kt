package com.quirkyalarm.activity.introduction

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter


class IntroductionViewPagerAdapter(fm: FragmentManager) :
    FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

    override fun getItem(position: Int): Fragment {
        when (position) {
            0 -> return IntroPuzzleFragment()
            1 -> return IntroAnimationFragment()
            2 -> return IntroDifficultyFragment()
        }
        return IntroPuzzleFragment()
    }

    override fun getCount(): Int {
        return 3
    }
}