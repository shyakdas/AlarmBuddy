package com.quirkyalarm.notification

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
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
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.services.NotificationAlarmService
import com.quirkyalarm.theme.ThemeViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SOUND_SERVICE
import com.quirkyalarm.utils.QuirkyAlarmUtilsUtils
import kotlinx.android.synthetic.main.notification_fragment.*

class NotificationFragment : BaseFragment(), ItemClickListener {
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
    private lateinit var fragmentManager: FragmentTransaction

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.notification_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        stopBackgroundService()
        initView()
        initData()
        initViewModel()
        initAlarmOffViewModel()
        initSnoozeViewModel()
        initTimeData()
        initThemeData()
    }

    private fun stopBackgroundService() {
        val intent = Intent(activity, NotificationAlarmService::class.java)
        intent.putExtra(SOUND_SERVICE, false)
        activity?.startService(intent)
    }

    override fun onResume() {
        super.onResume()
        if (isCorrectSelection) releaseExoPlayer()
        else {
            setUpMusic(alarmModel?.themeId as Int)
        }
    }

    private fun initData() {
        if (arguments != null) {
            alarmModel = arguments?.getParcelable(ALARM_KEY)
        }
    }

    private fun initView() {
        mMasterList = ArrayList()
    }

    private fun getLayoutManager(): RecyclerView.LayoutManager {
        when (alarmModel?.difficultyId) {
            QuirkyAlarmConstant.LABEL_LOW ->
                return GridLayoutManager(context, 3)
            QuirkyAlarmConstant.LABEL_MEDIUM ->
                return GridLayoutManager(context, 4)
            QuirkyAlarmConstant.LABEL_HIGH ->
                return GridLayoutManager(context, 4)
        }
        return GridLayoutManager(context, 3)
    }


    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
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
                            updateList(3)
                        }
                        QuirkyAlarmConstant.HAMSTER_THEME_KEY -> {
                            val activateTheme = (0..15).random()
                            mMasterList.addAll(theme.subList(0, 16))
                            mMasterList[activateTheme].isActiveTheme = true
                            updateList(4)
                        }
                        else -> {
                            val activateTheme = (0..18).random()
                            mMasterList.addAll(theme)
                            mMasterList[activateTheme].isActiveTheme = true
                            updateList(5)
                        }
                    }
                }
            })
    }

    private fun updateList(rows: Int) {
        mMasterList.shuffle()
        Handler().postDelayed({
            notification_recycler_view.layoutManager = getLayoutManager()
            notification_recycler_view.adapter =
                NotificationAdapter(mMasterList, this, getVerticalHeight(rows))
        }, 1000)
    }

    private fun getVerticalHeight(rows: Int): Int {
        val height = notification_recycler_view.measuredHeight
        return height / rows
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
                fragmentManager = childFragmentManager.beginTransaction()
                fragmentManager.replace(R.id.notification, notificationOptionFragment)
                fragmentManager.commitAllowingStateLoss()
            } else {
                context?.let { QuirkyAlarmUtilsUtils.onVibration(it) }
                QuirkyAlarmUtilsUtils.snackBar(
                    context,
                    getString(R.string.try_again),
                    notification
                )
                notification_recycler_view.adapter?.notifyDataSetChanged()
            }
        }
    }


    override fun onPause() {
        super.onPause()
        releaseExoPlayer()
        if (isAlarmOff || isSnoozeOff) {
            activity?.finish()
            // clear notification
        } else {
            sendNotification()
        }
    }

    private fun sendNotification() {
        val intent = Intent(activity, NotificationAlarmService::class.java)
        intent.putExtra(SOUND_SERVICE, true)
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        activity?.startService(intent)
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
            DefaultRenderersFactory(context),
            DefaultTrackSelector(adaptiveTrackSelectionFactory),
            DefaultLoadControl()
        )
        prepareExoPlayer(themeAudio)
        simpleExoPlayer.playWhenReady = true
    }

    private fun prepareExoPlayer(audio: Int) {
        val dataSpec = DataSpec(RawResourceDataSource.buildRawResourceUri(audio))
        val rawResourceDataSource = RawResourceDataSource(context)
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
        //alarm_time.text = alarmModel?.mAlarmTime
    }
}