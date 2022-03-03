package com.quirkyalarm.screens.intro.fragment

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import kotlinx.android.synthetic.main.fragment_intro_welcome.*

class IntroWelcomeFragment : BaseFragment(R.layout.fragment_intro_welcome) {

    override fun initView() {
        welcomeNextButton.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.welcomeFragment, IntroHowWorkFragment()).addToBackStack(null)
                .commitAllowingStateLoss()
            requireActivity().supportFragmentManager.executePendingTransactions()
        }
    }
}