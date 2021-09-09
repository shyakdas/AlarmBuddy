package com.quirkyalarm.base

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

abstract class BaseFragment(int: Int) : Fragment(int) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initData()
    }

    open fun initData() {

    }

    open fun initView() {
        // Child class will implement
    }
}