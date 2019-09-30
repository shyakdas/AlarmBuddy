package com.quirkyalarm.theme

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.v4.view.ViewPager
import android.support.v4.view.ViewPager.OnPageChangeListener
import android.view.LayoutInflater
import android.view.View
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
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.home.HomeViewModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.GifViewPagerAdapter
import kotlinx.android.synthetic.main.activity_theme.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.item_theme_tab.view.*

open class ThemeActivity : BaseActivity(), View.OnClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var simpleExoplayer: SimpleExoPlayer
    private var playbackPosition = 0L
    private val bandwidthMeter by lazy {
        DefaultBandwidthMeter()
    }
    private val adaptiveTrackSelectionFactory by lazy {
        AdaptiveTrackSelection.Factory(bandwidthMeter)
    }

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
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
    }

    // Initialize the view model data
    open fun initThemeData() {
        homeViewModel.initThemeData().observe(this, Observer<List<ThemeModel>> { mList ->
            initTab(mList!! as ArrayList<ThemeModel>)
        })
    }

    // Init Tab { This is a dynamic viewpager}
    private fun initTab(list: ArrayList<ThemeModel>) {
        list.forEach {
            val tabView: View = LayoutInflater.from(this).inflate(R.layout.item_theme_tab, null)
            tabs_container.addTab(
                tabs_container.newTab().setCustomView(tabView)
            )
            Glide.with(this).asGif().load(it.themeResourceID).into(tabView.theme_image)
            tabView.theme_name.text = it.themeName
        }
        val adapter = GifViewPagerAdapter(supportFragmentManager, tabs_container.tabCount, list)
        pager.adapter = adapter
        pager.offscreenPageLimit = list.size
        pager.addOnPageChangeListener(object : OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {}
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                releaseExoPlayer()

                when (position) {
                    0 -> initializeExoPlayer(R.raw.kittyparty)
                    1 -> initializeExoPlayer(R.raw.hamster)
                    2 -> initializeExoPlayer(R.raw.penguine)
                }
            }
        })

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
                onBackPressed()
        }
    }

    override fun onPositiveButtonClick() {
    }

    override fun onStart() {
        super.onStart()
        initializeExoPlayer(R.raw.kittyparty)
        initMuteStatus()
    }

    override fun onStop() {
        releaseExoPlayer()
        super.onStop()
    }

    private fun initMuteStatus() {
        themeViewModel.mutableMuteStatus.observe(this, Observer { muteStatus ->
            if (muteStatus != null && muteStatus) {
                simpleExoplayer.volume = 0f
            } else {
                simpleExoplayer.volume = simpleExoplayer.volume
            }
        })
    }

    private fun initializeExoPlayer(themeAudio: Int) {
        simpleExoplayer = ExoPlayerFactory.newSimpleInstance(
            DefaultRenderersFactory(this),
            DefaultTrackSelector(adaptiveTrackSelectionFactory),
            DefaultLoadControl()
        )

        prepareExoPlayer(themeAudio)
        simpleExoplayer.playWhenReady = true
    }

    private fun releaseExoPlayer() {
        playbackPosition = simpleExoplayer.currentPosition
        simpleExoplayer.release()
    }

    private fun prepareExoPlayer(audio: Int) {
        val dataSpec = DataSpec(RawResourceDataSource.buildRawResourceUri(audio))
        val rawResourceDataSource = RawResourceDataSource(this)
        rawResourceDataSource.open(dataSpec)
        var factory = DataSource.Factory { rawResourceDataSource }
        val audioSource = ExtractorMediaSource(
            rawResourceDataSource.uri,
            factory, DefaultExtractorsFactory(), null, null
        )
        simpleExoplayer.prepare(audioSource)
    }
}