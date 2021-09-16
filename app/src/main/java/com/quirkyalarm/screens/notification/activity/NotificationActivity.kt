package com.quirkyalarm.screens.notification.activity

import android.content.*
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.os.Handler
import android.text.format.DateFormat
import android.view.Display
import android.view.Window
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.screens.difficulty.viewmodel.DifficultyViewModel
import com.quirkyalarm.screens.notification.adapter.NotificationAdapter
import com.quirkyalarm.screens.notification.fragment.NotificationOptionFragment
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyCustomToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.activity_notification.*
import java.time.LocalTime

@AndroidEntryPoint
class NotificationActivity : BaseActivity(R.layout.activity_notification), ItemClickListener {

    private val difficultyViewModel by viewModels<DifficultyViewModel> { defaultViewModelProviderFactory }
    private lateinit var mMasterList: ArrayList<ThemeItemModel>
    private var isCorrectSelection = false
    private var sharedPreferences: SharedPreferences? = null
    private var difficultyId: Int = QuirkyAlarmConstant.DIFFICULTY_LABEL_LOW
    private var themeId: Int = QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY

    private val broadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == ConstantsAndStatics.ACTION_DESTROY_RING_ALARM_ACTIVITY) {
                finish()
            } else if (intent.action == Intent.ACTION_SCREEN_OFF) {
                val displayManager = context.getSystemService(DISPLAY_SERVICE) as DisplayManager
                for (display in displayManager.displays) {
                    if (display.state == Display.STATE_OFF) {
                        onPowerButtonPressed()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedPreferences =
            getSharedPreferences(ConstantsAndStatics.SHARED_PREF_FILE_NAME, MODE_PRIVATE)
        setAlarmTime()
        val win: Window = window
        win.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
        win.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        initView()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        themeId = intent.extras!!.getInt(ConstantsAndStatics.BUNDLE_THEME, -1)

        difficultyId = intent.extras!!.getInt(ConstantsAndStatics.BUNDLE_DIFFICULTY_LEVEL, -1)

        val vibration =
            intent.extras!!.getBoolean(ConstantsAndStatics.BUNDLE_VIBRATION_STATUS, false)

        val volume = intent.extras!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME, -1)

        val intentFilter = IntentFilter()
        intentFilter.addAction(ConstantsAndStatics.ACTION_DESTROY_RING_ALARM_ACTIVITY)
        intentFilter.addAction(Intent.ACTION_SCREEN_OFF)
        intentFilter.addAction(Intent.ACTION_SCREEN_ON)
        registerReceiver(broadcastReceiver, intentFilter)

        initThemeData()
    }

    private fun setAlarmTime() {
        val localTime = LocalTime.now()
        if (DateFormat.is24HourFormat(this)) {
            alarm_time.text = resources.getString(
                R.string.time_24hour,
                localTime.hour, localTime.minute
            )
        } else {
            val amPm = if (localTime.hour < 12) "AM" else "PM"
            when (localTime.hour) {
                in 1..12 -> {
                    alarm_time.text = resources.getString(
                        R.string.time_12hour,
                        localTime.hour, localTime.minute, amPm
                    )
                }
                in 13..23 -> {
                    alarm_time.text = resources.getString(
                        R.string.time_12hour,
                        localTime.hour - 12, localTime.minute, amPm
                    )
                }
                else -> {
                    alarm_time.text = resources.getString(
                        R.string.time_12hour,
                        localTime.hour + 12, localTime.minute, amPm
                    )
                }
            }
        }
    }

    override fun initView() {
        mMasterList = ArrayList()
    }

    override fun onBackPressed() {
        // Disable the back press
    }

    private fun getLayoutManager(): RecyclerView.LayoutManager {
        when (difficultyId) {
            QuirkyAlarmConstant.LABEL_LOW ->
                return GridLayoutManager(this, 3)
            QuirkyAlarmConstant.LABEL_MEDIUM ->
                return GridLayoutManager(this, 4)
            QuirkyAlarmConstant.LABEL_HIGH ->
                return GridLayoutManager(this, 4)
        }
        return GridLayoutManager(this, 3)
    }

    private fun initThemeData() {
        difficultyViewModel.getDifficultyData(themeId)
            .observe(this, { theme ->
                if (theme != null) {
                    mMasterList.clear()
                    when (difficultyId) {
                        QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY -> {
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
                QuirkyCustomToast.cancelAllToast()
                navigateToNotificationOptionFragment()
            } else {
                QuirkyCustomToast.initToast(this)
                QuirkyCustomToast.infoToast(this, getString(R.string.try_again))
            }
        }
    }

    private fun navigateToNotificationOptionFragment() {
        val manager: FragmentManager = supportFragmentManager
        val transaction: FragmentTransaction = manager.beginTransaction()

        val notificationOptionFragment = NotificationOptionFragment()
        val bundle = Bundle()
        notificationOptionFragment.arguments = bundle
        transaction.add(
            R.id.notification,
            notificationOptionFragment,
            QuirkyAlarmConstant.NOTIFICATION_OPTION
        )
        transaction.addToBackStack(null)
        transaction.commit()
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

    private fun onPowerButtonPressed() {
        val intent: Intent
        val powerBtnAction: Int = sharedPreferences!!.getInt(
            ConstantsAndStatics.SHARED_PREF_KEY_DEFAULT_POWER_BTN_OPERATION,
            ConstantsAndStatics.DISMISS
        )
        if (powerBtnAction == ConstantsAndStatics.DISMISS) {
            intent = Intent(ConstantsAndStatics.ACTION_CANCEL_ALARM)
            sendBroadcast(intent)
            finish()
        } else if (powerBtnAction == ConstantsAndStatics.SNOOZE) {
            intent = Intent(ConstantsAndStatics.ACTION_SNOOZE_ALARM)
            sendBroadcast(intent)
            finish()
        }
    }
}