package com.quirkyalarm.screens.intro.fragment

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import kotlinx.android.synthetic.main.fragment_intro_how_work.*

class IntroHowWorkFragment : BaseFragment(R.layout.fragment_intro_how_work) {

    override fun initView() {
        howNextButton.setOnClickListener {
            trackClickEvent(QuirkyAnalyticsEventsKey.INTRO_HOW_WORK_BUTTON)
            requireActivity().supportFragmentManager.beginTransaction()
                .setCustomAnimations(
                    R.anim.enter_from_right,
                    R.anim.exit_to_left,
                    R.anim.enter_from_left,
                    R.anim.exit_to_right
                )
                .replace(R.id.howWorkFragment, IntroFindCulpritFragment())
                .addToBackStack(null).commit()
            requireActivity().supportFragmentManager.executePendingTransactions()
        }

        howPrevButton.setOnClickListener {
            requireActivity().onBackPressed()
        }
    }
}