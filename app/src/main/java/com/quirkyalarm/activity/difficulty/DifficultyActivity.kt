package com.quirkyalarm.activity.difficulty

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.google.android.material.tabs.TabLayout
import com.quirkyalarm.R
import com.quirkyalarm.activity.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.DifficultyLabelPagerAdapter
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_HIGH
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_MEDIUM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ONE_POSITION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TWO_POSITION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ZERO_POSITION
import com.quirkyalarm.viewmodel.home.HomeViewModel
import com.quirkyalarm.viewmodel.theme.ThemeViewModel
import kotlinx.android.synthetic.main.activity_difficulty.*
import kotlinx.android.synthetic.main.activity_theme.pager
import kotlinx.android.synthetic.main.activity_theme.tabs_container
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.item_theme_tab.view.*


class DifficultyActivity : BaseActivity(), View.OnClickListener, TabLayout.OnTabSelectedListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var homeViewModel: HomeViewModel
    private var themeModel: ThemeModel? = null
    private var position = 0
    private lateinit var difficultyLabelList: ArrayList<DifficultyModel>
    private var difficultyModel: DifficultyModel? = null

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
        themeModel = intent?.getParcelableExtra(THEME_KEY)
        difficultyModel = intent?.getParcelableExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY)
    }

    private fun initView() {
        back_button.setOnClickListener(this)
        activate.setOnClickListener(this)
    }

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
            initLabelTab()
        })
    }

    private fun initLabelTab() {
        difficultyLabelList.forEach {
            setUpTabs(it)
        }
        setUpAdapter()
        tabs_container.addOnTabSelectedListener(this)
        pager.addOnPageChangeListener(TabLayout.TabLayoutOnPageChangeListener(tabs_container))
        preSelectTab()
    }

    private fun setUpTabs(difficultyModel: DifficultyModel) {
        val tabView = LayoutInflater.from(this).inflate(R.layout.item_label_tab, null)
        tabs_container.addTab(
            tabs_container.newTab().setCustomView(tabView)
        )
        tabView?.theme_name?.text = difficultyModel.label
        if (difficultyModel.isActive) {
            initButton(difficultyModel)
            tabView?.theme_name?.background =
                ContextCompat.getDrawable(this, R.drawable.background_text_rectangle_blue)
            tabView?.theme_name?.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary))
        } else {
            tabView?.theme_name?.setTextColor(ContextCompat.getColor(this, R.color.black))
        }
    }

    private fun setUpAdapter() {
        val adapter = themeModel?.let {
            DifficultyLabelPagerAdapter(
                supportFragmentManager,
                tabs_container.tabCount,
                difficultyLabelList,
                it
            )
        }
        pager.adapter = adapter
        pager.offscreenPageLimit = difficultyLabelList.size
    }

    private fun preSelectTab() {
        difficultyLabelList.forEach {
            if (it.isActive) {
                when (it.difficultyId) {
                    LABEL_LOW -> {
                        tabs_container.getTabAt(ZERO_POSITION)?.select()
                    }
                    LABEL_MEDIUM -> {
                        tabs_container.getTabAt(ONE_POSITION)?.select()
                    }
                    LABEL_HIGH -> {
                        tabs_container.getTabAt(TWO_POSITION)?.select()
                    }
                }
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

    private fun navigateBack() {
        onBackPressed()
    }

    override fun initAlarmManager() {
        // No Need
    }

    private fun activateDifficulty() {
        val intent = Intent(this, AlarmSettingActivity::class.java)
        when (position) {
            ZERO_POSITION -> {
                intent.putExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY, LABEL_LOW)
            }
            ONE_POSITION -> {
                intent.putExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY, LABEL_MEDIUM)
            }
            TWO_POSITION -> {
                intent.putExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY, LABEL_HIGH)
            }
        }
        themeViewModel.onActivateDifficultyLogEvent(position)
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

    override fun onTabReselected(tab: TabLayout.Tab?) {

    }

    override fun onTabUnselected(tab: TabLayout.Tab?) {
        val view = tab?.customView
        view?.theme_name?.background =
            ContextCompat.getDrawable(this, R.drawable.tab_item_selector)
        view?.theme_name?.setTextColor(ContextCompat.getColor(this, R.color.black))
    }

    override fun onTabSelected(tab: TabLayout.Tab?) {
        val view = tab?.customView
        view?.theme_name?.background =
            ContextCompat.getDrawable(this, R.drawable.background_text_rectangle_blue)
        view?.theme_name?.setTextColor(
            ContextCompat.getColor(
                this,
                R.color.colorPrimary
            )
        )
        pager.currentItem = tab?.position as Int
        position = tab.position
        initButton(difficultyLabelList[position])
        themeViewModel.onTapDifficultyChangeLogEvent(tab.position)
    }
}