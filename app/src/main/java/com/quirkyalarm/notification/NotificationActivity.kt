package com.quirkyalarm.notification

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.GridLayoutManager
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
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.services.NotificationAlarmService
import com.quirkyalarm.theme.ThemeViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGU_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SOUND_SERVICE
import com.quirkyalarm.utils.QuirkyAlarmUtilsUtils
import kotlinx.android.synthetic.main.activity_notification.*

class NotificationActivity : BaseActivity(), ItemClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mMasterList: ArrayList<ThemeItemModel>
    private var isAlarmOff: Boolean = false
    private var isSnoozeOff: Boolean = false
    private var isCorrectSelection = false
    private lateinit var alarmModel: AlarmModel
    private lateinit var simpleExoPlayer: SimpleExoPlayer
    private var playbackPosition = 0L
    private val bandwidthMeter by lazy {
        DefaultBandwidthMeter()
    }
    private val adaptiveTrackSelectionFactory by lazy {
        AdaptiveTrackSelection.Factory(bandwidthMeter)
    }

    companion object {
        val TAG = NotificationActivity::class.java.name
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)
        stopBackgroundService()
        initView()
        initData()
        initAdapter()
        initViewModel()
        initThemeData()
        initAlarmOffViewModel()
        initSnoozeViewModel()
        initTimeData()
    }

    private fun stopBackgroundService() {
        val intent = Intent(this, NotificationAlarmService::class.java)
        intent.putExtra(SOUND_SERVICE, false)
        startService(intent)
    }

    override fun onResume() {
        super.onResume()
        if (isCorrectSelection) releaseExoPlayer()
        else {
            setUpMusic(alarmModel.themeId)
        }
    }

    override fun onRestart() {
        super.onRestart()
        stopBackgroundService()
    }

    private fun initData() {
        if (intent != null) {
            val intentData: String? = intent?.getStringExtra(ALARM_KEY)
            alarmModel = Gson().fromJson(intentData, AlarmModel::class.java)
        }
    }

    private fun initView() {
        mMasterList = ArrayList()
    }

    private fun initAdapter() {
        when (alarmModel.difficultyId) {
            CAT_THEME_KEY -> theme_recycler_view.layoutManager =
                GridLayoutManager(this, 3)
            HAMSTER_THEME_KEY -> theme_recycler_view.layoutManager =
                GridLayoutManager(this, 4)
            PENGU_THEME_KEY -> theme_recycler_view.layoutManager =
                GridLayoutManager(this, 5)
        }
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    private fun initThemeData() {
        themeViewModel.getDifficultyData(alarmModel.themeId).observe(this, Observer { theme ->
            if (theme != null) {
                mMasterList.clear()
                when (alarmModel.difficultyId) {
                    CAT_THEME_KEY -> {
                        val activateTheme = (0..9).random()
                        mMasterList.addAll(theme.subList(0, 9))
                        mMasterList[activateTheme].isActiveTheme = true
                        updateList(mMasterList, 3)
                    }
                    HAMSTER_THEME_KEY -> {
                        val activateTheme = (0..16).random()
                        mMasterList.addAll(theme.subList(0, 16))
                        mMasterList[activateTheme].isActiveTheme = true
                        updateList(mMasterList, 4)
                    }
                    else -> {
                        val activateTheme = (0..19).random()
                        mMasterList.addAll(theme)
                        mMasterList[activateTheme].isActiveTheme = true
                        updateList(mMasterList, 4)
                    }
                }
            }
        })
    }

    private fun updateList(themeList: ArrayList<ThemeItemModel>, rows: Int) {
        themeList.shuffle()
        theme_recycler_view.adapter =
            NotificationAdapter(themeList, this, getVerticalHeight(rows))
    }

    private fun getVerticalHeight(rows: Int): Int {
        val height = theme_recycler_view.measuredHeight
        return height / rows
    }

    override fun onPositiveButtonClick() {
        // don't do any thing, Need to remove
    }

    override fun onItemClick(position: Int) {
        if (position >= 0) {
            if (mMasterList[position].isActiveTheme) {
                isCorrectSelection = true
                releaseExoPlayer()
                val notificationOptionFragment = NotificationOptionFragment()
                val bundle = Bundle()
                bundle.putParcelable(ALARM_KEY, alarmModel)
                notificationOptionFragment.arguments = bundle
                addFragment(R.id.notification, notificationOptionFragment)
            } else {
                QuirkyAlarmUtilsUtils.onVibration(this)
                QuirkyAlarmUtilsUtils.snackBar(
                    this,
                    getString(R.string.try_again),
                    notification_view
                )
                theme_recycler_view.adapter?.notifyDataSetChanged()
            }
        }
    }

    override fun onBackPressed() {
        // Disable the back press
    }

    override fun onPause() {
        super.onPause()
        releaseExoPlayer()
        if (isAlarmOff || isSnoozeOff) {
            finish()
            // clear notification
        } else {
            sendNotification()
        }
    }

    private fun sendNotification() {
        val intent = Intent(this, NotificationAlarmService::class.java)
        intent.putExtra(SOUND_SERVICE, true)
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        startService(intent)
    }

    private fun initAlarmOffViewModel() {
        themeViewModel.mutableIsAlarmOff.observe(this, Observer { alarmOff ->
            run {
                if (!alarmOff!!) {
                    isAlarmOff = false
                } else if (alarmOff) {
                    isAlarmOff = true
                }
            }
        })
    }

    private fun initSnoozeViewModel() {
        themeViewModel.mutableSnoozeAlarm.observe(this, Observer { snoozeOff ->
            run {
                if (!snoozeOff!!) {
                    isSnoozeOff = false
                } else if (snoozeOff) {
                    isSnoozeOff = true
                }
            }
        })
    }

    private fun setUpMusic(position: Int) {
        when (position) {
            CAT_THEME_KEY -> initializeExoPlayer(R.raw.kittyparty)
            HAMSTER_THEME_KEY -> initializeExoPlayer(R.raw.hamster)
            PENGU_THEME_KEY -> initializeExoPlayer(R.raw.penguine)
        }
    }

    private fun releaseExoPlayer() {
        playbackPosition = simpleExoPlayer.currentPosition
        simpleExoPlayer.release()
    }

    private fun initializeExoPlayer(themeAudio: Int) {
        simpleExoPlayer = ExoPlayerFactory.newSimpleInstance(
            DefaultRenderersFactory(this),
            DefaultTrackSelector(adaptiveTrackSelectionFactory),
            DefaultLoadControl()
        )
        prepareExoPlayer(themeAudio)
        simpleExoPlayer.playWhenReady = true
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

    override fun onDestroy() {
        super.onDestroy()
        releaseExoPlayer()
    }

    private fun initTimeData() {
        alarm_time.text = alarmModel.mAlarmTime
    }
}