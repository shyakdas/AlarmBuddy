package com.quirkyalarm.screens.intro.fragment

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import kotlinx.android.synthetic.main.fragment_intro_welcome.*

class IntroWelcomeFragment : BaseFragment(R.layout.fragment_intro_welcome) {

    override fun initView() {
        welcomeNextButton.setOnClickListener {
            trackClickEvent(QuirkyAnalyticsEventsKey.INTRO_WELCOME_BUTTON)
            requireActivity().supportFragmentManager.beginTransaction()
                .setCustomAnimations(
                    R.anim.enter_from_right,
                    R.anim.exit_to_left,
                    R.anim.enter_from_left,
                    R.anim.exit_to_right
                )
                .replace(R.id.welcomeFragment, IntroHowWorkFragment()).addToBackStack(null)
                .commitAllowingStateLoss()
            requireActivity().supportFragmentManager.executePendingTransactions()
        }
    }
}