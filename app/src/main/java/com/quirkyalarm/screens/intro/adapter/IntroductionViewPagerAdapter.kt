package com.quirkyalarm.screens.intro.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.quirkyalarm.screens.intro.fragment.IntroEndFragment
import com.quirkyalarm.screens.intro.fragment.IntroHowWorkFragment
import com.quirkyalarm.screens.intro.fragment.IntroFindCulpritFragment
import com.quirkyalarm.screens.intro.fragment.IntroWelcomeFragment
import kotlinx.coroutines.ExperimentalCoroutinesApi

@ExperimentalCoroutinesApi
class IntroductionViewPagerAdapter(fm: FragmentManager) :
    FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

    override fun getItem(position: Int): Fragment {
        when (position) {
            0 -> return IntroWelcomeFragment()
            1 -> return IntroHowWorkFragment()
            2 -> return IntroFindCulpritFragment()
            3 -> return IntroEndFragment()
        }
        return IntroWelcomeFragment()
    }

    override fun getCount(): Int {
        return 4
    }
}