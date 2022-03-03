package com.quirkyalarm.screens.intro.fragment

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import kotlinx.android.synthetic.main.fragment_intro_how_work.*

class IntroHowWorkFragment : BaseFragment(R.layout.fragment_intro_how_work) {

    override fun initView() {
        howNextButton.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.howWorkFragment, IntroFindCulpritFragment())
                .addToBackStack(null).commit()
            requireActivity().supportFragmentManager.executePendingTransactions()
        }

        howPrevButton.setOnClickListener {
            requireActivity().onBackPressed()
        }
    }
}