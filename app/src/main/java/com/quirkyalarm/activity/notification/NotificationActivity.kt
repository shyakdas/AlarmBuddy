package com.quirkyalarm.activity.notification

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.view.Window
import android.view.WindowManager
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.exoplayer2.*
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
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.adapter.notification.NotificationAdapter
import com.quirkyalarm.fragment.notification.NotificationOptionFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.services.NotificationAlarmService
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyCustomToast
import com.quirkyalarm.viewmodel.theme.ThemeViewModel
import kotlinx.android.synthetic.main.activity_notification.*

class NotificationActivity : BaseActivity(R.layout.activity_notification), ItemClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mMasterList: ArrayList<ThemeItemModel>
    private var isAlarmOff: Boolean = false
    private var isSnoozeOff: Boolean = false
    private var isCorrectSelection = false
    private var alarmModel: AlarmModel? = null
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
        val win: Window = window
        win.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
        win.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        stopBackgroundService()
        initView()
        initData()
        initAlarmOffViewModel()
        initSnoozeViewModel()
        initTimeData()
        initThemeData()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setSystemVolumeMax()
    }

    private fun setSystemVolumeMax() {
        val audioManager: AudioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
            0
        )
    }

    private fun stopBackgroundService() {
        val intent = Intent(this, NotificationAlarmService::class.java)
        intent.putExtra(QuirkyAlarmConstant.SOUND_SERVICE, false)
        startService(intent)
    }

    override fun onResume() {
        super.onResume()
        if (isCorrectSelection) releaseExoPlayer()
        else {
            stopBackgroundService()
            setUpMusic(alarmModel?.themeId as Int)
        }
    }

     override fun initView() {
        mMasterList = ArrayList()
    }

    private fun initData() {
        if (intent != null) {
            val intentData: String? = intent?.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
            alarmModel = Gson().fromJson(intentData, AlarmModel::class.java)
            themeViewModel.onAlarmSuccessLogEvent(alarmModel!!)
        }
    }

    override fun initAlarmManager() {

    }

    override fun onBackPressed() {
        // Disable the back press
    }

    private fun getLayoutManager(): RecyclerView.LayoutManager {
        when (alarmModel?.difficultyId) {
            QuirkyAlarmConstant.LABEL_LOW ->
                return GridLayoutManager(this, 3)
            QuirkyAlarmConstant.LABEL_MEDIUM ->
                return GridLayoutManager(this, 4)
            QuirkyAlarmConstant.LABEL_HIGH ->
                return GridLayoutManager(this, 4)
        }
        return GridLayoutManager(this, 3)
    }


    override fun initViewModel() {
        themeViewModel =
            ViewModelProvider(this, defaultViewModelProviderFactory).get(ThemeViewModel::class.java)
    }

    private fun initThemeData() {
        themeViewModel.getDifficultyData(alarmModel?.themeId as Int)
            .observe(this, Observer { theme ->
                if (theme != null) {
                    mMasterList.clear()
                    when (alarmModel?.difficultyId) {
                        QuirkyAlarmConstant.CAT_THEME_KEY -> {
                            val activateTheme = (0..8).random()
                            mMasterList.addAll(theme.subList(0, 9))
                            mMasterList[activateTheme].isActiveTheme = true
                            updateList(3, 3)
                        }
                        QuirkyAlarmConstant.HAMSTER_THEME_KEY -> {
                            val activateTheme = (0..15).random()
                            mMasterList.addAll(theme.subList(0, 16))
                            mMasterList[activateTheme].isActiveTheme = true
                            updateList(4, 4)
                        }
                        else -> {
                            val activateTheme = (0..18).random()
                            mMasterList.addAll(theme)
                            mMasterList[activateTheme].isActiveTheme = true
                            updateList(5, 4)
                        }
                    }
                }
            })
    }

    private fun updateList(horizontal: Int, vertical: Int) {
        mMasterList.shuffle()
        Handler().postDelayed({
            notification_recycler_view.layoutManager = getLayoutManager()
            notification_recycler_view.adapter =
                NotificationAdapter(
                    mMasterList,
                    this,
                    getVerticalHeight(horizontal),
                    getHorizontalWidth(vertical),
                    this
                )
        }, 1000)
    }

    private fun getVerticalHeight(rows: Int): Int {
        val height = notification_recycler_view.measuredHeight
        return height / rows
    }

    private fun getHorizontalWidth(rows: Int): Int {
        val height = notification_recycler_view.measuredWidth
        return height / rows
    }

    override fun onItemClick(position: Int) {
        if (position >= 0) {
            if (mMasterList[position].isActiveTheme) {
                isCorrectSelection = true
                releaseExoPlayer()
                QuirkyCustomToast.cancelAllToast()
                navigateToNotificationOptionFragment()
                themeViewModel.onCorrectTapLogEvent()
            } else {
                QuirkyCustomToast.initToast(this)
                QuirkyCustomToast.infoToast(this, getString(R.string.try_again))
                themeViewModel.onWrongTapLogEvent()
            }
        }
    }

    private fun navigateToNotificationOptionFragment() {
        val manager: FragmentManager = supportFragmentManager
        val transaction: FragmentTransaction = manager.beginTransaction()

        val notificationOptionFragment = NotificationOptionFragment()
        val bundle = Bundle()
        bundle.putParcelable(QuirkyAlarmConstant.ALARM_KEY, alarmModel)
        notificationOptionFragment.arguments = bundle
        transaction.add(R.id.notification, notificationOptionFragment, QuirkyAlarmConstant.NOTIFICATION_OPTION)
        transaction.addToBackStack(null)
        transaction.commit()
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
        intent.putExtra(QuirkyAlarmConstant.SOUND_SERVICE, true)
        intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, Gson().toJson(alarmModel))
        startService(intent)
    }

    private fun initAlarmOffViewModel() {
        themeViewModel.mutableIsAlarmOff.observe(this, Observer { alarmOff ->
            run {
                if (!alarmOff) {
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
                if (!snoozeOff) {
                    isSnoozeOff = false
                } else if (snoozeOff) {
                    isSnoozeOff = true
                }
            }
        })
    }

    private fun setUpMusic(position: Int) {
        when (position) {
            QuirkyAlarmConstant.CAT_THEME_KEY -> initializeExoPlayer(R.raw.kittyparty)
            QuirkyAlarmConstant.HAMSTER_THEME_KEY -> initializeExoPlayer(R.raw.hamster)
            QuirkyAlarmConstant.PENGU_THEME_KEY -> initializeExoPlayer(R.raw.penguine)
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
        simpleExoPlayer.volume = 1f
        simpleExoPlayer.repeatMode = Player.REPEAT_MODE_ONE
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
        alarm_time.text = alarmModel?.mAlarmTime
    }
}