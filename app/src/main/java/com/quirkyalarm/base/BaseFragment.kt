package com.quirkyalarm.base

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction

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

    fun viewVisibilityIsVisible(view: View) {
        view.visibility = View.VISIBLE
    }

    fun viewVisibilityGone(view: View) {
        view.visibility = View.GONE
    }
}