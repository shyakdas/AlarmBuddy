package com.quirkyalarm.difficulty

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.home.HomeViewModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.theme.ThemeViewModel
import com.quirkyalarm.utils.DifficultyLabelPagerAdapter
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import kotlinx.android.synthetic.main.activity_theme.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.item_theme_tab.view.*


class DifficultyActivity : BaseActivity(), View.OnClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var themeModel: ThemeModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_difficulty)
        viewVisibilityGone(delete)
        screen_name.text = getString(R.string.difficulty_level)
        initData()
        initView()
        initViewModel()
        initThemeData()
    }

    private fun initData() {
        themeModel = intent?.getParcelableExtra(THEME_KEY)!!
    }

    private fun initView() {
        back_button.setOnClickListener(this)
    }

    // Initialize the ViewModel
    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
    }

    private fun initThemeData() {
        homeViewModel.initDifficultyData().observe(this, Observer<List<DifficultyModel>> { mList ->
            initLabelTab(mList!! as ArrayList<DifficultyModel>)
        })
    }

    private fun initLabelTab(list: ArrayList<DifficultyModel>) {
        for (i in 0 until list.size) {
            val tabView: View = LayoutInflater.from(this).inflate(R.layout.item_label_tab, null)
            tabs_container.addTab(tabs_container.newTab().setCustomView(tabView))
            tabView.theme_name.text = list[i].label

            if (i == 0) {
                tabView.theme_name.background =
                    ContextCompat.getDrawable(this, R.drawable.background_text_rectangle_black)
                tabView.theme_name.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary))
            } else {
                tabView.theme_name.setTextColor(ContextCompat.getColor(this, R.color.black))
            }
        }

        val adapter =
            DifficultyLabelPagerAdapter(
                supportFragmentManager,
                tabs_container.tabCount,
                list,
                themeModel
            )
        pager.adapter = adapter
        pager.offscreenPageLimit = list.size
        pager.addOnPageChangeListener(TabLayout.TabLayoutOnPageChangeListener(tabs_container))
        tabs_container.addOnTabSelectedListener(onTabSelectedListener(pager, this))
    }

    private fun onTabSelectedListener(
        pager: ViewPager,
        context: Context
    ): TabLayout.OnTabSelectedListener {
        return object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val view = tab.customView
                view!!.theme_name.background =
                    ContextCompat.getDrawable(context, R.drawable.background_text_rectangle_black)
                view.theme_name.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary))
                pager.currentItem = tab.position
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
                val view = tab.customView
                view!!.theme_name.background =
                    ContextCompat.getDrawable(context, R.drawable.tab_item_selector)
                view.theme_name.setTextColor(ContextCompat.getColor(context, R.color.black))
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