package com.quirkyalarm.screens.intro.fragment

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.widget.imageutil.QAImageUtil
import kotlinx.android.synthetic.main.fragment_intro_animaition.*

class IntroAnimationFragment : BaseFragment(R.layout.fragment_intro_animaition) {

    override fun initData() {
        QAImageUtil.loadGif(slideImageView, R.drawable.slide2, null)
    }
}