package com.quirkyalarm.screens.difficulty.activity

import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.google.android.material.tabs.TabLayout
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.alarmsettings.activity.SettingActivity
import com.quirkyalarm.screens.difficulty.viewmodel.DifficultyViewModel
import com.quirkyalarm.utils.DifficultyLabelPagerAdapter
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.activity_difficulty.*
import kotlinx.android.synthetic.main.activity_theme.pager
import kotlinx.android.synthetic.main.activity_theme.tabs_container
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.item_theme_tab.view.*

@AndroidEntryPoint
class DifficultyActivity : BaseActivity(R.layout.activity_difficulty), View.OnClickListener,
    TabLayout.OnTabSelectedListener {

    private val difficultyViewModel by viewModels<DifficultyViewModel> { defaultViewModelProviderFactory }
    private var themeModel: ThemeModel? = null
    private var position = 0
    private lateinit var difficultyLabelList: ArrayList<DifficultyModel>
    private var difficultyModel: DifficultyModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewVisibilityGone(delete)
        screen_name.text = getString(R.string.difficulty_level)
        initData()
        initView()
        initThemeData()
    }

    private fun initData() {
        themeModel = intent?.getParcelableExtra(QuirkyAlarmConstant.THEME_KEY)
        difficultyModel = intent?.getParcelableExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY)
    }

    override fun initView() {
        back_button.setOnClickListener(this)
        activate.setOnClickListener(this)
    }

    private fun initThemeData() {
        difficultyViewModel.getDifficultyStateList().observe(this) { mList ->
            difficultyLabelList = mList as ArrayList<DifficultyModel>
            if (difficultyModel != null) {
                difficultyLabelList.forEach {
                    it.isActive = it == difficultyModel
                }
            }
            initLabelTab()
        }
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
                    QuirkyAlarmConstant.LABEL_LOW -> {
                        tabs_container.getTabAt(QuirkyAlarmConstant.ZERO_POSITION)?.select()
                    }
                    QuirkyAlarmConstant.LABEL_MEDIUM -> {
                        tabs_container.getTabAt(QuirkyAlarmConstant.ONE_POSITION)?.select()
                    }
                    QuirkyAlarmConstant.LABEL_HIGH -> {
                        tabs_container.getTabAt(QuirkyAlarmConstant.TWO_POSITION)?.select()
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

    private fun activateDifficulty() {
        val intent = Intent(this, SettingActivity::class.java)
        when (position) {
            QuirkyAlarmConstant.ZERO_POSITION -> {
                intent.putExtra(
                    QuirkyAlarmConstant.ACTIVATE_DIFFICULTY,
                    QuirkyAlarmConstant.LABEL_LOW
                )
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ACTIVATED_DIFFICULTY_TYPE,
                    "Low level"
                )
            }
            QuirkyAlarmConstant.ONE_POSITION -> {
                intent.putExtra(
                    QuirkyAlarmConstant.ACTIVATE_DIFFICULTY,
                    QuirkyAlarmConstant.LABEL_MEDIUM
                )
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ACTIVATED_DIFFICULTY_TYPE,
                    "Medium level"
                )
            }
            QuirkyAlarmConstant.TWO_POSITION -> {
                intent.putExtra(
                    QuirkyAlarmConstant.ACTIVATE_DIFFICULTY,
                    QuirkyAlarmConstant.LABEL_HIGH
                )
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ACTIVATED_DIFFICULTY_TYPE,
                    "High level"
                )
            }
        }
        setResult(RESULT_OK, intent)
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
        // Track Event
        trackClickEventWithData(
            QuirkyAnalyticsEventsKey.ON_TAB_CHANGE_IN_DIFFICULTY,
            position.toString()
        )
    }
}