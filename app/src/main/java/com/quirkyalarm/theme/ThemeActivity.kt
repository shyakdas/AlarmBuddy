package com.quirkyalarm.theme

import android.os.Bundle
import android.support.design.widget.TabLayout
import android.view.View
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.utils.ViewPagerAdapter
import kotlinx.android.synthetic.main.activity_theme.*
import kotlinx.android.synthetic.main.header_layout.*


class ThemeActivity : BaseActivity(), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theme)
        screen_name.text = getString(R.string.animation)
        viewVisibilityGone(delete)
        initView()
    }

    private fun initView(){
        for (k in 0..9) {
            tabs_container.addTab(tabs_container.newTab().setText("" + k))
        }

        val adapter = ViewPagerAdapter(supportFragmentManager, tabs_container.tabCount)
        pager.adapter = adapter
        pager.offscreenPageLimit = 1
        pager.addOnPageChangeListener(TabLayout.TabLayoutOnPageChangeListener(tabs_container))

        if (tabs_container.tabCount == 2) {
            tabs_container.tabMode = TabLayout.MODE_FIXED
        } else {
            tabs_container.tabMode = TabLayout.MODE_SCROLLABLE
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.back_button ->
                navigateBack()
        }
    }

    // On Back press
    private fun navigateBack() {
        onBackPressed()
    }
}