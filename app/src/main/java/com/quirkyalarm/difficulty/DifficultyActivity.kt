package com.quirkyalarm.difficulty

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.home.HomeViewModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.theme.ThemeViewModel
import com.quirkyalarm.utils.DifficultyLabelPagerAdapter
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import kotlinx.android.synthetic.main.activity_difficulty.*
import kotlinx.android.synthetic.main.activity_theme.pager
import kotlinx.android.synthetic.main.activity_theme.tabs_container
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.item_theme_tab.view.*


class DifficultyActivity : BaseActivity(), View.OnClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var themeModel: ThemeModel
    private var position = 0
    private lateinit var difficultyLabelList: ArrayList<DifficultyModel>
    private var difficultyModel: DifficultyModel? = null
    private var tabView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_difficulty)
        tabView = LayoutInflater.from(this).inflate(R.layout.item_label_tab, null)
        viewVisibilityGone(delete)
        screen_name.text = getString(R.string.difficulty_level)
        initData()
        initView()
        initViewModel()
        initThemeData()
    }

    private fun initData() {
        themeModel = intent?.getParcelableExtra(THEME_KEY)!!
        difficultyModel = intent?.getParcelableExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY)
    }

    private fun initView() {
        back_button.setOnClickListener(this)
        activate.setOnClickListener(this)
    }

    // Initialize the ViewModel
    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
    }

    private fun initThemeData() {
        homeViewModel.initDifficultyData().observe(this, Observer<List<DifficultyModel>> { mList ->
            difficultyLabelList = mList as ArrayList<DifficultyModel>
            if (difficultyModel != null) {
                difficultyLabelList.forEach {
                    it.isActive = it == difficultyModel
                }

            }
            initLabelTab(difficultyLabelList)
        })
    }

    private fun initLabelTab(list: ArrayList<DifficultyModel>) {
        list.forEach {
            setUpTabs(it)
        }
        setUpAdapter(list)
        setUpPageAndTabListener()
    }

    private fun setUpTabs(difficultyModel: DifficultyModel) {
        tabs_container.addTab(
            tabs_container.newTab().setCustomView(tabView)
        )
        tabView?.theme_name?.text = difficultyModel.label
        if (difficultyModel.isActive) {
            initButton(difficultyModel)
            tabView?.theme_name?.background =
                ContextCompat.getDrawable(this, R.drawable.background_text_rectangle_black)
            tabView?.theme_name?.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary))
        } else {
            tabView?.theme_name?.setTextColor(ContextCompat.getColor(this, R.color.black))
        }
    }

    private fun setUpAdapter(list: ArrayList<DifficultyModel>) {
        val adapter = DifficultyLabelPagerAdapter(
            supportFragmentManager,
            tabs_container.tabCount,
            list,
            themeModel
        )
        pager.adapter = adapter
        pager.offscreenPageLimit = list.size
        list.forEach {
            if (it.isActive) {
                when (it.difficultyId) {
                    101 -> pager.currentItem = 0
                    102 -> pager.currentItem = 1
                    103 -> pager.currentItem = 2
                }
            }
        }
         tabs_container.setupWithViewPager(pager)
    }

    private fun setUpPageAndTabListener() {
        pager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {

            override fun onPageScrollStateChanged(state: Int) {

            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {

            }
        })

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
                view?.theme_name?.background =
                    ContextCompat.getDrawable(context, R.drawable.background_text_rectangle_black)
                view?.theme_name?.setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.colorPrimary
                    )
                )
                pager.currentItem = tab.position
                position = tab.position
                initButton(difficultyLabelList[position])
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
                val view = tab.customView
                view?.theme_name?.background =
                    ContextCompat.getDrawable(context, R.drawable.tab_item_selector)
                view?.theme_name?.setTextColor(ContextCompat.getColor(context, R.color.black))
            }

            override fun onTabReselected(tab: TabLayout.Tab) {

            }
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.back_button ->
                navigateBack()
            R.id.activate -> {
                activateDifficulty()
            }
        }
    }

    // On Back press
    private fun navigateBack() {
        onBackPressed()
    }

    override fun onPositiveButtonClick() {

    }

    private fun activateDifficulty() {
        val intent = Intent(this, AlarmSettingActivity::class.java)
        when (position) {
            0 -> {
                intent.putExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY, 101)
            }
            1 -> {
                intent.putExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY, 102)
            }

            2 -> {
                intent.putExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY, 103)
            }
        }
        setResult(QuirkyAlarmConstant.REQUEST_CODE_FOR_DIFFICULTY_LEVEL, intent)
        finish()
    }

    private fun initButton(difficultyModel: DifficultyModel) {
        if (difficultyModel.isActive) {
            activate.visibility = View.GONE
            currently_active.visibility = View.VISIBLE
        } else {
            activate.visibility = View.VISIBLE
            currently_active.visibility = View.GONE
        }
    }
}