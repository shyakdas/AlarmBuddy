package com.quirkyalarm.screens.intro.fragment

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import kotlinx.android.synthetic.main.fragment_intro_find_culprit.*

class IntroFindCulpritFragment : BaseFragment(R.layout.fragment_intro_find_culprit) {

    override fun initView() {
        culpritNextButton.setOnClickListener {
            trackClickEvent(QuirkyAnalyticsEventsKey.INTRO_FIND_CULPRIT_BUTTON)
            requireActivity().supportFragmentManager.beginTransaction()
                .setCustomAnimations(
                    R.anim.enter_from_right,
                    R.anim.exit_to_left,
                    R.anim.enter_from_left,
                    R.anim.exit_to_right
                )
                .replace(R.id.introEndFragment, IntroEndFragment())
                .addToBackStack(null)
                .commit()
            requireActivity().supportFragmentManager.executePendingTransactions()
        }

        culpritPrevButton.setOnClickListener {
            requireActivity().onBackPressed()
        }
    }
}