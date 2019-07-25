package com.quirkyalarm.theme

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.v4.view.ViewPager
import android.view.LayoutInflater
import android.view.View
import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.GifTab
import com.quirkyalarm.utils.GifViewPagerAdapter
import kotlinx.android.synthetic.main.activity_theme.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.item_theme_tab.view.*


open class ThemeActivity : BaseActivity(), View.OnClickListener {

     lateinit var themeViewModel: ThemeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theme)
        screen_name.text = getString(R.string.animation)
        initView()
        viewVisibilityGone(delete)
        initViewModel()
        initThemeData()
    }

    open fun initView() {
        back_button.setOnClickListener(this)
    }

    // Initialize the ViewModel
    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    // Initialize the view model data
    open fun initThemeData() {
        themeViewModel.themeTab().observe(this, Observer<ArrayList<GifTab>> { mGifList ->
            if (mGifList != null) {
                initTab(mGifList)
            }
        })
    }

    // Init Tab { This is a dynamic viewpager}
    private fun initTab(list: ArrayList<GifTab>) {
        for (i in 0 until list.size) {
            val tabView: View = LayoutInflater.from(this).inflate(R.layout.item_theme_tab, null)
            tabs_container.addTab(
                tabs_container.newTab().setCustomView(tabView)
            )
            Glide.with(this).asGif().load(list[i].themeResourceID!!).into(tabView.theme_image)
            tabView.theme_name.text = list[i].themeName
        }

        val adapter = GifViewPagerAdapter(supportFragmentManager, tabs_container.tabCount, list)
        pager.adapter = adapter
        pager.offscreenPageLimit = list.size
        pager.addOnPageChangeListener(TabLayout.TabLayoutOnPageChangeListener(tabs_container))
        tabs_container.setOnTabSelectedListener(onTabSelectedListener(pager))
    }

    open fun onTabSelectedListener(pager: ViewPager): TabLayout.OnTabSelectedListener {
        return object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                pager.currentItem = tab.position
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {

            }

            override fun onTabReselected(tab: TabLayout.Tab) {

            }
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

    override fun onPositiveButtonClick() {

    }
}