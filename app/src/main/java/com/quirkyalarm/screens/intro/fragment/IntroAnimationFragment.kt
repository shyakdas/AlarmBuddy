package com.quirkyalarm.screens.intro.fragment

import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.screens.base.fragment.BaseFragment
import kotlinx.android.synthetic.main.fragment_intro_animaition.*

class IntroAnimationFragment : BaseFragment(R.layout.fragment_intro_animaition){

    override fun initViewModel() {
        // TODO Need to delete
    }

    override fun initData() {
        Glide.with(this).asGif().load(R.drawable.slide2)
            .into(slideImageView)
    }
}