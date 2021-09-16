package com.quirkyalarm.screens.notification.activity

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Vibrator
import android.util.Log
import android.view.Display
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.screens.difficulty.viewmodel.DifficultyViewModel
import com.quirkyalarm.screens.notification.adapter.NotificationAdapter
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyCustomToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.activity_notification.*

@AndroidEntryPoint
class NotificationActivity : BaseActivity(R.layout.activity_notification), ItemClickListener,
    View.OnClickListener {
    private val difficultyViewModel by viewModels<DifficultyViewModel> { defaultViewModelProviderFactory }
    private lateinit var mMasterList: ArrayList<ThemeItemModel>
    private var isAlarmOff: Boolean = false
    private var isSnoozeOff: Boolean = false
    private var isCorrectSelection = false
    private var alarmModel: AlarmModel? = null

    private val broadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == ConstantsAndStatics.ACTION_DESTROY_RING_ALARM_ACTIVITY) {
                finish()
            } else if (intent.action == Intent.ACTION_SCREEN_OFF) {
                val displayManager = context.getSystemService(DISPLAY_SERVICE) as DisplayManager
                for (display in displayManager.displays) {
                    if (display.state == Display.STATE_OFF) {
                        //   onPowerButtonPressed()
                    }
                }
            }
        }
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
        // TODO Need to delete later
        snoozeButton.setOnClickListener(this)
        cancelButton.setOnClickListener(this)

        val message = intent.extras!!.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE, "")
        Log.d("TAG", "NotificationMessage==$message")
        val theme = intent.extras!!.getInt(ConstantsAndStatics.BUNDLE_THEME, -1)
        Log.d("TAG", "NotificationTHEME==$theme")

        val difficulty = intent.extras!!.getInt(ConstantsAndStatics.BUNDLE_DIFFICULTY_LEVEL, -1)
        Log.d("TAG", "NotificationDifficulty==$difficulty")

        val vibration = intent.extras!!.getBoolean(ConstantsAndStatics.BUNDLE_VIBRATION_STATUS, false)
        Log.d("TAG", "NotificationVIBRATIOIN==$vibration")

        val volume = intent.extras!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME, -1)
        Log.d("TAG", "NotificationVOLUME==$volume")


        val intentFilter = IntentFilter()
        intentFilter.addAction(ConstantsAndStatics.ACTION_DESTROY_RING_ALARM_ACTIVITY)
        intentFilter.addAction(Intent.ACTION_SCREEN_OFF)
        intentFilter.addAction(Intent.ACTION_SCREEN_ON)
        registerReceiver(broadcastReceiver, intentFilter)
    }

    private fun setAlarmVolume(volume: Int) {
        val audioManager: AudioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            volume / 5,
            0
        )
    }

    private fun stopBackgroundService() {
        // TODO Need to Handle
    }

    override fun onResume() {
        super.onResume()
//        if (isCorrectSelection) {
//            // TODO Need to handle
//        } else {
//            stopBackgroundService()
//            setUpMusic(alarmModel?.themeId as Int)
//        }
    }

    override fun initView() {
        mMasterList = ArrayList()
    }

    private fun initData() {
        if (intent != null) {
//            val intentData: String? = intent?.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
//            alarmModel = Gson().fromJson(intentData, AlarmModel::class.java)
//            setAlarmVolume(alarmModel!!.volume)
//            enableOrDisableVibration(alarmModel!!.vibrationStatus)
        }
    }

    private fun enableOrDisableVibration(isVibration: Boolean) {
        val pattern = longArrayOf(2000, 2000, 2000, 2000, 2000, 2000, 2000, 2000, 2000, 2000, 2000)
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    override fun onBackPressed() {
        // Disable the back press
    }

    private fun getLayoutManager(): RecyclerView.LayoutManager {
//        when (alarmModel?.difficultyId) {
//            QuirkyAlarmConstant.LABEL_LOW ->
//                return GridLayoutManager(this, 3)
//            QuirkyAlarmConstant.LABEL_MEDIUM ->
//                return GridLayoutManager(this, 4)
//            QuirkyAlarmConstant.LABEL_HIGH ->
//                return GridLayoutManager(this, 4)
//        }
        return GridLayoutManager(this, 3)
    }

    private fun initThemeData() {
//        difficultyViewModel.getDifficultyData(alarmModel?.themeId as Int)
//            .observe(this, { theme ->
//                if (theme != null) {
//                    mMasterList.clear()
//                    when (alarmModel?.difficultyId) {
//                        QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY -> {
//                            val activateTheme = (0..8).random()
//                            mMasterList.addAll(theme.subList(0, 9))
//                            mMasterList[activateTheme].isActiveTheme = true
//                            updateList(3, 3)
//                        }
//                        QuirkyAlarmConstant.HAMSTER_THEME_KEY -> {
//                            val activateTheme = (0..15).random()
//                            mMasterList.addAll(theme.subList(0, 16))
//                            mMasterList[activateTheme].isActiveTheme = true
//                            updateList(4, 4)
//                        }
//                        else -> {
//                            val activateTheme = (0..18).random()
//                            mMasterList.addAll(theme)
//                            mMasterList[activateTheme].isActiveTheme = true
//                            updateList(5, 4)
//                        }
//                    }
//                }
//            })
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
                enableOrDisableVibration(false)
                QuirkyCustomToast.cancelAllToast()
                navigateToNotificationOptionFragment()
            } else {
                QuirkyCustomToast.initToast(this)
                QuirkyCustomToast.infoToast(this, getString(R.string.try_again))
            }
        }
    }

    private fun navigateToNotificationOptionFragment() {
//        val manager: FragmentManager = supportFragmentManager
//        val transaction: FragmentTransaction = manager.beginTransaction()
//
//        val notificationOptionFragment = NotificationOptionFragment()
//        val bundle = Bundle()
//        bundle.putParcelable(QuirkyAlarmConstant.ALARM_KEY, alarmModel)
//        notificationOptionFragment.arguments = bundle
//        transaction.add(
//            R.id.notification,
//            notificationOptionFragment,
//            QuirkyAlarmConstant.NOTIFICATION_OPTION
//        )
//        transaction.addToBackStack(null)
//        transaction.commit()
    }

    override fun onPause() {
        super.onPause()
        if (isAlarmOff || isSnoozeOff) {
            finish()
            // clear notification
        } else {
            startBackgroundServiceForAlarmSound()
        }
    }

    private fun startBackgroundServiceForAlarmSound() {
        // Todo Need to handle
    }

    private fun initAlarmOffViewModel() {
        // TODO Need to fix this logic
//        themeViewModel.mutableIsAlarmOff.observe(this, Observer { alarmOff ->
//            run {
//                if (!alarmOff) {
//                    isAlarmOff = false
//                } else if (alarmOff) {
//                    isAlarmOff = true
//                }
//            }
//        })
    }

    private fun initSnoozeViewModel() {
        // TODO Need to fix this logic

//        themeViewModel.mutableSnoozeAlarm.observe(this, Observer { snoozeOff ->
//            run {
//                if (!snoozeOff) {
//                    isSnoozeOff = false
//                } else if (snoozeOff) {
//                    isSnoozeOff = true
//                }
//            }
//        })
    }

    private fun setUpMusic(position: Int) {
        when (position) {
            QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY -> {
                // TODO Need to handle
            }
            QuirkyAlarmConstant.HAMSTER_THEME_KEY -> {
                // TODO Need to handle
            }
            QuirkyAlarmConstant.PENGU_THEME_KEY -> {
                // TODO Need to handle
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(broadcastReceiver)
    }

    private fun initTimeData() {
//        alarm_time.text = alarmModel?.mAlarmTime
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.snoozeButton -> {

            }

            R.id.cancelButton -> {
                val intent1 = Intent(ConstantsAndStatics.ACTION_CANCEL_ALARM)
                sendBroadcast(intent1)
                finish()
            }
        }
    }
}