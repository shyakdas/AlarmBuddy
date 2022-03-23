package com.quirkyalarm.screens.theme.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.android.material.tabs.TabLayout
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.alarmsettings.activity.SettingActivity
import com.quirkyalarm.screens.theme.viewmodel.ThemeViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmExoPlayer
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import com.quirkyalarm.utils.QuirkyViewPagerAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.activity_theme.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.item_theme_tab.*
import kotlinx.android.synthetic.main.item_theme_tab.view.*


@AndroidEntryPoint
open class ThemeActivity : BaseActivity(R.layout.activity_theme), View.OnClickListener,
    TabLayout.OnTabSelectedListener {
    private val themeViewModel by viewModels<ThemeViewModel> { defaultViewModelProviderFactory }
    private lateinit var mThemeTone: ImageView
    private var activateThemeId = 101
    private var position = 0
    private var themeList = ArrayList<ThemeModel>()
    private var isAlreadySelected = false
    private var isMute: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen_name.text = getString(R.string.animation)
        viewVisibilityGone(delete)
        initThemeData()
        initData()
    }

    private fun initData() {
        activateThemeId = intent.getIntExtra(
            QuirkyAlarmConstant.ACTIVATE_THEME,
            QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY
        )
        when (activateThemeId) {
            QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY -> {
                QuirkyAlarmExoPlayer.initializePlayer(
                    this,
                    R.raw.kittyparty
                )
            }
            QuirkyAlarmConstant.HAMSTER_THEME_KEY -> {
                QuirkyAlarmExoPlayer.initializePlayer(
                    this,
                    R.raw.hamster
                )
            }
            QuirkyAlarmConstant.PENGU_THEME_KEY -> {
                QuirkyAlarmExoPlayer.initializePlayer(
                    this,
                    R.raw.penguine
                )
            }
        }
    }

    override fun initView() {
        back_button.setOnClickListener(this)
        mThemeTone = findViewById(R.id.mute_tone)
        mThemeTone.setOnClickListener(this)
        activate.setOnClickListener(this)
    }

    // Initialize the view model data
    open fun initThemeData() {
        themeViewModel.getThemeListItem().observe(this) { mList ->
            themeList = mList as ArrayList<ThemeModel>
            mList.forEach {
                it.isActiveTheme = activateThemeId == it.themeId
            }
            initTab()
        }
    }

    // Init Tab { This is a dynamic viewpager}
    private fun initTab() {
        themeList.forEach {
            setUpTabs(it)
        }
        setUpAdapter()
        pager.addOnPageChangeListener(TabLayout.TabLayoutOnPageChangeListener(tabs_container))
        tabs_container.addOnTabSelectedListener(this)
        preSelectTab()
        if (activateThemeId == 101) isAlreadySelected = false
    }

    private fun setUpTabs(themeModel: ThemeModel) {
        val tabView: View = LayoutInflater.from(this).inflate(R.layout.item_theme_tab, null)
        tabs_container.addTab(
            tabs_container.newTab().setCustomView(tabView)
        )
        Glide.with(this).load(themeModel.themeResourceID).into(tabView.theme_image)
        tabView.theme_name.text = themeModel.themeName
        if (themeModel.isActiveTheme) {
            initButton(themeModel)
            tabView.theme_name.setTextColor(ContextCompat.getColor(this, R.color.black))
            tabView.theme_image.background =
                ContextCompat.getDrawable(this, R.drawable.background_circle_blue)
            active_selection.visibility = View.VISIBLE
        }
    }

    private fun setUpAdapter() {
        val adapter =
            QuirkyViewPagerAdapter(supportFragmentManager, tabs_container.tabCount, themeList)
        pager.adapter = adapter
        pager.offscreenPageLimit = themeList.size
    }

    private fun preSelectTab() {
        themeList.forEach {
            if (it.isActiveTheme) {
                isAlreadySelected = true
                when (it.themeId) {
                    QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY ->
                        tabs_container.getTabAt(QuirkyAlarmConstant.ZERO_POSITION)?.select()
                    QuirkyAlarmConstant.HAMSTER_THEME_KEY ->
                        tabs_container.getTabAt(QuirkyAlarmConstant.ONE_POSITION)?.select()
                    QuirkyAlarmConstant.PENGU_THEME_KEY ->
                        tabs_container.getTabAt(QuirkyAlarmConstant.TWO_POSITION)?.select()
                }
            }
        }
    }

    override fun onTabReselected(p0: TabLayout.Tab?) {

    }

    override fun onTabUnselected(tab: TabLayout.Tab?) {
        tab?.position?.let { setUpMusic(it) }
        val view = tab?.customView
        view?.theme_image?.background =
            ContextCompat.getDrawable(this, R.drawable.background_circle_white)
        view?.theme_name?.setTextColor(ContextCompat.getColor(this, R.color.grey))
        if (isAlreadySelected)
            view?.active_selection?.visibility = View.GONE
    }

    override fun onTabSelected(tab: TabLayout.Tab?) {
        trackClickEvent(QuirkyAnalyticsEventsKey.ON_TAB_CHANGE_IN_ALARM_BUDDY)
        tab?.position?.let { setUpMusic(it) }
        val view = tab?.customView
        view?.theme_image?.background =
            ContextCompat.getDrawable(this, R.drawable.background_circle_blue)
        view?.theme_name?.setTextColor(ContextCompat.getColor(this, R.color.black))
        pager.currentItem = tab!!.position
        if (isAlreadySelected)
            view?.active_selection?.visibility = View.VISIBLE
        isAlreadySelected = false
        position = tab.position
        initButton(themeList[position])
        setUpMusic(position)
    }

    private fun setUpMusic(position: Int) {
        QuirkyAlarmExoPlayer.releasePlayer()
        when (position) {
            QuirkyAlarmConstant.ZERO_POSITION -> {
                QuirkyAlarmExoPlayer.initializePlayer(
                    this,
                    R.raw.kittyparty
                )
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ON_TAB_CHANGE_IN_ALARM_BUDDY,
                    "Quirky Party"
                )
            }

            QuirkyAlarmConstant.ONE_POSITION -> {
                QuirkyAlarmExoPlayer.initializePlayer(
                    this,
                    R.raw.hamster
                )
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ON_TAB_CHANGE_IN_ALARM_BUDDY,
                    "Hamster"
                )
            }
            QuirkyAlarmConstant.TWO_POSITION -> {
                QuirkyAlarmExoPlayer.initializePlayer(
                    this,
                    R.raw.penguine
                )
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ON_TAB_CHANGE_IN_ALARM_BUDDY,
                    "Penguin"
                )
            }
        }
        setAudioVolume()
    }

    private fun setAudioVolume() {
        if (isMute) {
            QuirkyAlarmExoPlayer.mutePlayer()
        } else {
            QuirkyAlarmExoPlayer.unMutePlayer()
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.back_button -> {
                onBackPressed()
                QuirkyAlarmExoPlayer.releasePlayer()
            }
            R.id.mute_tone -> {
                trackClickEvent(QuirkyAnalyticsEventsKey.MUTE_BUTTON_CLICKED)
                onToggleMute()
            }
            R.id.activate -> {
                activateTheme()
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        QuirkyAlarmExoPlayer.releasePlayer()
    }

    override fun onResume() {
        super.onResume()
        QuirkyAlarmExoPlayer.resumePlayer()
    }

    override fun onPause() {
        super.onPause()
        QuirkyAlarmExoPlayer.pausePlayer()
    }

    private fun onToggleMute() {
        if (isMute) {
            isMute = false
            mThemeTone.setImageDrawable(this.let {
                ContextCompat.getDrawable(
                    it,
                    R.drawable.ic_mute
                )
            })
            QuirkyAlarmExoPlayer.unMutePlayer()
            // Track Event
            trackClickEventWithData(QuirkyAnalyticsEventsKey.MUTE_BUTTON_CLICKED, "false")
        } else {
            // Track Event
            trackClickEventWithData(QuirkyAnalyticsEventsKey.MUTE_BUTTON_CLICKED, "true")
            isMute = true
            mThemeTone.setImageDrawable(this.let {
                ContextCompat.getDrawable(
                    it,
                    R.drawable.ic_unmute
                )
            })
            QuirkyAlarmExoPlayer.mutePlayer()
        }
    }

    private fun initButton(themeModel: ThemeModel) {
        if (themeModel.isActiveTheme) {
            activate.visibility = View.GONE
            currently_active.visibility = View.VISIBLE
        } else {
            activate.visibility = View.VISIBLE
            currently_active.visibility = View.GONE
        }
    }

    private fun activateTheme() {
        val intent = Intent(this, SettingActivity::class.java)
        when (position) {
            QuirkyAlarmConstant.ZERO_POSITION -> {
                intent.putExtra(
                    QuirkyAlarmConstant.ACTIVATE_THEME,
                    QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY
                )
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ACTIVATED_ALARM_BUDDY,
                    "Quirky Party Theme"
                )
            }
            QuirkyAlarmConstant.ONE_POSITION -> {
                intent.putExtra(
                    QuirkyAlarmConstant.ACTIVATE_THEME,
                    QuirkyAlarmConstant.HAMSTER_THEME_KEY
                )
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ACTIVATED_ALARM_BUDDY,
                    "Hamster theme"
                )
            }
            QuirkyAlarmConstant.TWO_POSITION -> {
                intent.putExtra(
                    QuirkyAlarmConstant.ACTIVATE_THEME,
                    QuirkyAlarmConstant.PENGU_THEME_KEY
                )
                // Track Event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.ACTIVATED_ALARM_BUDDY,
                    "Penguin Theme"
                )
            }
        }
        setResult(RESULT_OK, intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        QuirkyAlarmExoPlayer.releasePlayer()
    }
}