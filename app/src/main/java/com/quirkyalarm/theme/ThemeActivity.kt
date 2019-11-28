package com.quirkyalarm.theme

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.DefaultLoadControl
import com.google.android.exoplayer2.DefaultRenderersFactory
import com.google.android.exoplayer2.ExoPlayerFactory
import com.google.android.exoplayer2.SimpleExoPlayer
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
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.home.HomeViewModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.GifViewPagerAdapter
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ACTIVATE_THEME
import kotlinx.android.synthetic.main.activity_theme.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.item_theme_tab.view.*

open class ThemeActivity : BaseActivity(), View.OnClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var simpleExoPlayer: SimpleExoPlayer
    private lateinit var mThemeTone: ImageView
    private var playbackPosition = 0L
    private var activateThemeId = 101
    private val bandwidthMeter by lazy {
        DefaultBandwidthMeter()
    }
    private val adaptiveTrackSelectionFactory by lazy {
        AdaptiveTrackSelection.Factory(bandwidthMeter)
    }
    private var isMute: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theme)
        screen_name.text = getString(R.string.animation)
        initView()
        viewVisibilityGone(delete)
        initViewModel()
        initThemeData()
    }

    private fun initData() {
        activateThemeId = intent.getIntExtra(ACTIVATE_THEME, 101)
        when (activateThemeId) {
            101 -> initializeExoPlayer(R.raw.kittyparty)
            102 -> initializeExoPlayer(R.raw.hamster)
            103 -> initializeExoPlayer(R.raw.penguine)
        }
    }

    open fun initView() {
        back_button.setOnClickListener(this)
        mThemeTone = findViewById(R.id.mute_tone)
        mThemeTone.setOnClickListener(this)
    }

    // Initialize the ViewModel
    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
    }

    // Initialize the view model data
    open fun initThemeData() {
        homeViewModel.initThemeData().observe(this, Observer<List<ThemeModel>> { mList ->
            mList.forEach {
                it.isActiveTheme = activateThemeId == it.themeId
            }
            initTab(mList!! as ArrayList<ThemeModel>)
        })
    }

    // Init Tab { This is a dynamic viewpager}
    private fun initTab(list: ArrayList<ThemeModel>) {
        list.forEach {
            setUpTabs(it)
        }
        setUpAdapter(list)
        setUpPageAndTabListener()
    }

    private fun setUpTabs(themeModel: ThemeModel) {
        val tabView: View = LayoutInflater.from(this).inflate(R.layout.item_theme_tab, null)
        tabs_container.addTab(
            tabs_container.newTab().setCustomView(tabView)
        )
        Glide.with(this).asGif().load(themeModel.themeResourceID).into(tabView.theme_image)
        tabView.theme_name.text = themeModel.themeName
        if (themeModel.isActiveTheme) {
            tabView.theme_name.setTextColor(ContextCompat.getColor(this, R.color.black))
        }
        if (themeModel.isActiveTheme) {
            tabView.theme_image.background =
                ContextCompat.getDrawable(this, R.drawable.background_circle_black)
        }
    }

    private fun setUpAdapter(list: ArrayList<ThemeModel>) {
        val adapter = GifViewPagerAdapter(supportFragmentManager, tabs_container.tabCount, list)
        pager.adapter = adapter
        pager.offscreenPageLimit = list.size
        list.forEach {
            if (it.isActiveTheme) {
                when (it.themeId) {
                    101 -> pager.currentItem = 0
                    102 -> pager.currentItem = 1
                    103 -> pager.currentItem = 2
                }
            }
        }
    }

    private fun setUpPageAndTabListener() {
        pager.addOnPageChangeListener(object : OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {}
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                setUpMusic(position)
            }
        })

        pager.addOnPageChangeListener(TabLayout.TabLayoutOnPageChangeListener(tabs_container))
        tabs_container.addOnTabSelectedListener(onTabSelectedListener(pager, this))
    }

    private fun setUpMusic(position: Int) {
        releaseExoPlayer()
        when (position) {
            0 -> initializeExoPlayer(R.raw.kittyparty)
            1 -> initializeExoPlayer(R.raw.hamster)
            2 -> initializeExoPlayer(R.raw.penguine)
        }
    }

    open fun onTabSelectedListener(
        pager: ViewPager,
        context: Context
    ): TabLayout.OnTabSelectedListener {
        return object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                setUpMusic(tab.position)
                val view = tab.customView
                view!!.theme_image.background =
                    ContextCompat.getDrawable(context, R.drawable.background_circle_black)
                view.theme_name.setTextColor(ContextCompat.getColor(context, R.color.black))
                pager.currentItem = tab.position
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
                setUpMusic(tab.position)
                val view = tab.customView
                view!!.theme_image.background =
                    ContextCompat.getDrawable(context, R.drawable.background_circle_white)
                view.theme_name.setTextColor(ContextCompat.getColor(context, R.color.grey))
            }

            override fun onTabReselected(tab: TabLayout.Tab) {

            }
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.back_button ->
                onBackPressed()
            R.id.mute_tone -> onToggleMute()
        }
    }

    override fun onPositiveButtonClick() {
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
            simpleExoPlayer.playWhenReady = true
            simpleExoPlayer.volume = 100f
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
    }
}