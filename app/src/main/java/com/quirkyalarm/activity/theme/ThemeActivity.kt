package com.quirkyalarm.activity.theme

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.*
import com.google.android.exoplayer2.extractor.DefaultExtractorsFactory
import com.google.android.exoplayer2.source.ExtractorMediaSource
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DataSpec
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter
import com.google.android.exoplayer2.upstream.RawResourceDataSource
import com.google.android.material.tabs.TabLayout
import com.quirkyalarm.R
import com.quirkyalarm.activity.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.GifViewPagerAdapter
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.viewmodel.home.HomeViewModel
import com.quirkyalarm.viewmodel.theme.ThemeViewModel
import kotlinx.android.synthetic.main.activity_theme.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.item_theme_tab.*
import kotlinx.android.synthetic.main.item_theme_tab.view.*


open class ThemeActivity : BaseActivity(R.layout.activity_theme), View.OnClickListener,
    TabLayout.OnTabSelectedListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var simpleExoPlayer: SimpleExoPlayer
    private lateinit var mThemeTone: ImageView
    private var playbackPosition = 0L
    private var activateThemeId = 101
    private var position = 0
    private var themeList = ArrayList<ThemeModel>()
    private var isAlreadySelected = false
    private val bandwidthMeter by lazy {
        DefaultBandwidthMeter()
    }
    private val adaptiveTrackSelectionFactory by lazy {
        AdaptiveTrackSelection.Factory(bandwidthMeter)
    }
    private var isMute: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen_name.text = getString(R.string.animation)
        initView()
        viewVisibilityGone(delete)
        initThemeData()
    }

    private fun initData() {
        activateThemeId = intent.getIntExtra(QuirkyAlarmConstant.ACTIVATE_THEME, QuirkyAlarmConstant.CAT_THEME_KEY)
        when (activateThemeId) {
            QuirkyAlarmConstant.CAT_THEME_KEY -> initializeExoPlayer(R.raw.kittyparty)
            QuirkyAlarmConstant.HAMSTER_THEME_KEY -> initializeExoPlayer(R.raw.hamster)
            QuirkyAlarmConstant.PENGU_THEME_KEY -> initializeExoPlayer(R.raw.penguine)
        }
    }

    override fun initView() {
        back_button.setOnClickListener(this)
        mThemeTone = findViewById(R.id.mute_tone)
        mThemeTone.setOnClickListener(this)
        activate.setOnClickListener(this)
    }

    // Initialize the ViewModel
    override fun initViewModel() {
        themeViewModel =
            ViewModelProvider(this, defaultViewModelProviderFactory).get(ThemeViewModel::class.java)
        homeViewModel =
            ViewModelProvider(this, defaultViewModelProviderFactory).get(HomeViewModel::class.java)
    }

    // Initialize the view model data
    open fun initThemeData() {
        homeViewModel.initThemeData().observe(this, Observer { mList ->
            themeList = mList as ArrayList<ThemeModel>
            mList.forEach {
                it.isActiveTheme = activateThemeId == it.themeId
            }
            initTab()
        })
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
            GifViewPagerAdapter(supportFragmentManager, tabs_container.tabCount, themeList)
        pager.adapter = adapter
        pager.offscreenPageLimit = themeList.size
    }

    private fun preSelectTab() {
        themeList.forEach {
            if (it.isActiveTheme) {
                isAlreadySelected = true
                when (it.themeId) {
                    QuirkyAlarmConstant.CAT_THEME_KEY ->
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
        view!!.theme_image.background =
            ContextCompat.getDrawable(this, R.drawable.background_circle_white)
        view.theme_name.setTextColor(ContextCompat.getColor(this, R.color.grey))
        if (isAlreadySelected)
            view.active_selection.visibility = View.GONE
    }

    override fun onTabSelected(tab: TabLayout.Tab?) {
        tab?.position?.let { setUpMusic(it) }
        val view = tab?.customView
        view!!.theme_image.background =
            ContextCompat.getDrawable(this, R.drawable.background_circle_blue)
        view.theme_name.setTextColor(ContextCompat.getColor(this, R.color.black))
        pager.currentItem = tab.position
        if (isAlreadySelected)
            view.active_selection.visibility = View.VISIBLE
        isAlreadySelected = false
        position = tab.position
        initButton(themeList[position])
        setUpMusic(position)
        themeViewModel.onTapAnimationChangeLogEvent(tab.position)
    }

    private fun setUpMusic(position: Int) {
        releaseExoPlayer()
        when (position) {
            QuirkyAlarmConstant.ZERO_POSITION -> initializeExoPlayer(R.raw.kittyparty)
            QuirkyAlarmConstant.ONE_POSITION -> initializeExoPlayer(R.raw.hamster)
            QuirkyAlarmConstant.TWO_POSITION -> initializeExoPlayer(R.raw.penguine)
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.back_button ->
                onBackPressed()
            R.id.mute_tone -> onToggleMute()
            R.id.activate -> {
                activateTheme()
            }
        }
    }

    override fun initAlarmManager() {
    }

    override fun onStart() {
        super.onStart()
        initData()
    }

    override fun onStop() {
        releaseExoPlayer()
        super.onStop()
    }

    private fun initializeExoPlayer(themeAudio: Int) {
        simpleExoPlayer = ExoPlayerFactory.newSimpleInstance(
            DefaultRenderersFactory(this),
            DefaultTrackSelector(adaptiveTrackSelectionFactory),
            DefaultLoadControl()
        )

        prepareExoPlayer(themeAudio)
        simpleExoPlayer.repeatMode = Player.REPEAT_MODE_ONE
        simpleExoPlayer.playWhenReady = !isMute
    }

    private fun releaseExoPlayer() {
        playbackPosition = simpleExoPlayer.currentPosition
        simpleExoPlayer.release()
    }

    private fun prepareExoPlayer(audio: Int) {
        val dataSpec = DataSpec(RawResourceDataSource.buildRawResourceUri(audio))
        val rawResourceDataSource = RawResourceDataSource(this)
        rawResourceDataSource.open(dataSpec)
        val factory = DataSource.Factory { rawResourceDataSource }
        val audioSource = ExtractorMediaSource(
            rawResourceDataSource.uri,
            factory, DefaultExtractorsFactory(), null, null
        )
        simpleExoPlayer.prepare(audioSource)
    }

    private fun onToggleMute() {
        if (isMute) {
            isMute = false
            mThemeTone.setImageDrawable(this.let {
                ContextCompat.getDrawable(
                    it,
                    R.drawable.ic_unmute
                )
            })
            simpleExoPlayer.volume = simpleExoPlayer.volume
            simpleExoPlayer.volume = 100f
            simpleExoPlayer.playWhenReady = true

        } else {
            isMute = true
            mThemeTone.setImageDrawable(this.let {
                ContextCompat.getDrawable(
                    it,
                    R.drawable.ic_mute
                )
            })
            simpleExoPlayer.volume = 0f
        }
        themeViewModel.onMuteTuneLogEvent(isMute)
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
        themeViewModel.onActivateThemeLogEvent(position)
        val intent = Intent(this, AlarmSettingActivity::class.java)
        when (position) {
            QuirkyAlarmConstant.ZERO_POSITION -> {
                intent.putExtra(QuirkyAlarmConstant.ACTIVATE_THEME, QuirkyAlarmConstant.CAT_THEME_KEY)
            }
            QuirkyAlarmConstant.ONE_POSITION -> {
                intent.putExtra(QuirkyAlarmConstant.ACTIVATE_THEME, QuirkyAlarmConstant.HAMSTER_THEME_KEY)
            }
            QuirkyAlarmConstant.TWO_POSITION -> {
                intent.putExtra(QuirkyAlarmConstant.ACTIVATE_THEME, QuirkyAlarmConstant.PENGU_THEME_KEY)
            }
        }
        setResult(QuirkyAlarmConstant.REQUEST_CODE_FOR_THEME, intent)
        finish()
    }
}