package com.quirkyalarm.screens.intro.fragment

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import kotlinx.android.synthetic.main.fragment_intro_find_culprit.*

class IntroFindCulpritFragment : BaseFragment(R.layout.fragment_intro_find_culprit) {

    override fun initView() {
        culpritNextButton.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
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