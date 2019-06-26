package com.quirkyalarm.common

import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.view.View
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.theme.ThemeViewModel
import kotlinx.android.synthetic.main.header_layout.*

abstract class BaseThemeActivity : BaseActivity(), View.OnClickListener {

    protected lateinit var themeViewModel: ThemeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base_theme)
        viewVisibilityGone(delete)
        initViewModel()
        initThemeData()
    }


    protected abstract fun initThemeData()

    // Initialize the ViewModel
    protected open fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    protected abstract fun initView()
}
