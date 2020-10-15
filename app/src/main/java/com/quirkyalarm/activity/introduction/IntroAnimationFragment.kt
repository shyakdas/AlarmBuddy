package com.quirkyalarm.activity.introduction

import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.fragment.base.BaseFragment
import kotlinx.android.synthetic.main.fragment_intro_animaition.*

class IntroAnimationFragment :BaseFragment(R.layout.fragment_intro_animaition){
    override fun initViewModel() {

    }

    override fun initData() {
        Glide.with(this).asGif().load(R.drawable.slide2)
            .into(slideImageView)
    }
}