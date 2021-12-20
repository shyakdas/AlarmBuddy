package com.quirkyalarm.screens.intro.fragment

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.widget.imageutil.QAImageUtil
import kotlinx.android.synthetic.main.fragment_intro_puzzle.*

class IntroPuzzleFragment : BaseFragment(R.layout.fragment_intro_puzzle) {

    override fun initData() {
        QAImageUtil.loadGif(slideImageView, R.drawable.slide1, null)
    }
}