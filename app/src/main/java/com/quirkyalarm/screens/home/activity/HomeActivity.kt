package com.quirkyalarm.screens.home.activity

import android.app.AlarmManager
import android.app.AlarmManager.AlarmClockInfo
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.text.format.DateFormat
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.game.StopGifGameActivity
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.model.AlarmData
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.receiver.AlarmBroadcastReceiver
import com.quirkyalarm.screens.alarmsettings.activity.SettingActivity
import com.quirkyalarm.screens.home.adapter.AlarmAdapter
import com.quirkyalarm.screens.home.viewmodel.HomeViewModel
import com.quirkyalarm.screens.privacy.PrivacyActivity
import com.quirkyalarm.utils.BottomOffsetDecoration
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.QuirkyAlarmUtils
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.time.*
import java.time.format.DateTimeFormatter


@ExperimentalCoroutinesApi
@AndroidEntryPoint
open class HomeActivity : BaseActivity(R.layout.activity_home), View.OnClickListener,
    AlarmListener {
    private lateinit var alarmList: ArrayList<AlarmModel>
    private val homeViewModel by viewModels<HomeViewModel> { defaultViewModelProviderFactory }

    companion object {
        const val MODE_ADD_NEW_ALARM = 103
        const val MODE_ACTIVATE_EXISTING_ALARM = 604
        const val MODE_DELETE_ALARM = 504
        const val MODE_DEACTIVATE_ONLY = 509
        const val KEY_START_ACTIVITY = "startTheActivity"
    }

    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val intent: Intent? = result.data
                intent?.let {
                    initAlarmData(intent)
                }
            }
        }

    private val alarmItemClickLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val intent: Intent? = result.data
                intent?.let {
                    initUpdateAlarmData(intent)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        // Initialise the view model:
        homeViewModel.init()
        initialiseRecyclerView()
        initAlarmCount()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.home_option_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.rate_us -> {
                trackClickEvent(QuirkyAnalyticsEventsKey.RATE_US)
                QuirkyAlarmUtils.navigateToPlayStore(this)
                return true
            }
            R.id.privacy_policy -> {
                trackClickEvent(QuirkyAnalyticsEventsKey.PRIVACY_POLICY)
                navigateToPrivacy()
                return true
            }

            R.id.poc_gif_game -> {
                startActivity(Intent(this, StopGifGameActivity::class.java))
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun navigateToPrivacy() {
        val intent = Intent(this, PrivacyActivity::class.java)
        startActivity(intent)
    }

    private fun initAlarmCount() {
        homeViewModel.getTotalNumberOfAlarm().observe(this) {
            run {
                // Once the count of the alarm is 5 or greater than 5,
                // Displaying the rate popup
                if (it >= 5) showRateApp()
                it?.let {
                    initEmptyView(it)
                }
            }
        }
    }

    override fun initView() {
//        add_alarm.setOnClickListener(this)
//        recycler_view.layoutManager = LinearLayoutManager(this)
//        val offsetPx = resources.getDimension(R.dimen.dp_60)
//        val bottomOffsetDecoration = BottomOffsetDecoration(offsetPx.toInt())
//        recycler_view.addItemDecoration(bottomOffsetDecoration)
        setSupportActionBar(findViewById(R.id.toolbar))
        alarmList = ArrayList()
    }

    private fun initEmptyView(alarmCount: Int) {
//        if (alarmCount > 0) {
//            alarm_empty_state.visibility = View.GONE
//        } else {
//            alarm_empty_state.visibility = View.VISIBLE
//        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_alarm -> {
                navigateToAlarmSetting()
            }
        }
    }

    private fun navigateToAlarmSetting() {
        trackClickEvent(QuirkyAnalyticsEventsKey.ADD_ALARM)
        val intent = Intent(this, SettingActivity::class.java)
        intent.action = ConstantsAndStatics.ACTION_NEW_ALARM
        launcher.launch(intent)
    }

    private fun initialiseRecyclerView() {
        //recycler_view.adapter = AlarmAdapter(homeViewModel.getAlarmDataArrayList()!!, this, this)
    }

    private fun initAlarmData(intent: Intent) {
        val data = intent.extras?.getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)!!
        val alarmID: Int = homeViewModel.getAlarmId(
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE)
        )
        if (alarmID != 0) {
            deleteOrDeactivateAlarm(
                MODE_DELETE_ALARM,
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE)
            )
        }
        val alarmEntity = AlarmModel(
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE),
            true,
            data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_SNOOZE_ON),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_FREQUENCY),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME),
            data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_DAY),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MONTH),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_YEAR),
            data.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE)!!,
            data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_HAS_USER_CHOSEN_DATE),
            0,
            data.getBoolean(ConstantsAndStatics.BUNDLE_VIBRATION_STATUS),
            data.getInt(ConstantsAndStatics.BUNDLE_DIFFICULTY_LEVEL),
            data.getInt(ConstantsAndStatics.BUNDLE_THEME)
        )
        addOrActivateAlarm(
            MODE_ADD_NEW_ALARM,
            alarmEntity,
            data.getIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS)
        )
    }

    private fun initUpdateAlarmData(intent: Intent) {
        val data = intent.extras?.getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)!!

        deleteOrDeactivateAlarm(
            MODE_DELETE_ALARM,
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_OLD_ALARM_HOUR),
            data.getInt(ConstantsAndStatics.BUNDLE_KEY_OLD_ALARM_MINUTE)
        )
        if (data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_ALARM_DELETE)) {
            initAlarmCount()
        } else {
            val alarmEntity = AlarmModel(
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE),
                true,
                data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_SNOOZE_ON),
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS),
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_FREQUENCY),
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME),
                data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON),
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE),
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_DAY),
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MONTH),
                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_YEAR),
                data.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE)!!,
                data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_HAS_USER_CHOSEN_DATE), 0,
                data.getBoolean(ConstantsAndStatics.BUNDLE_VIBRATION_STATUS),
                data.getInt(ConstantsAndStatics.BUNDLE_DIFFICULTY_LEVEL),
                data.getInt(ConstantsAndStatics.BUNDLE_THEME)
            )
            addOrActivateAlarm(
                MODE_ADD_NEW_ALARM, alarmEntity,
                data.getIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS)
            )
        }
    }

    /**
     * Activates an alarm.
     * Adds the alarm to the database, depending on the `mode`, updates the `alarmAdapter`, and finally activates the alarm via [ ].
     * @param mode The mode. Can be either [.MODE_ADD_NEW_ALARM] or [.MODE_ACTIVATE_EXISTING_ALARM].
     * @param alarmEntity The [AlarmModel] object representing the alarm.
     * @param repeatDays The days on which the alarm is to repeat. Can be `null` is repeat is OFF.
     */
    private fun addOrActivateAlarm(
        mode: Int,
        alarmEntity: AlarmModel,
        repeatDays: java.util.ArrayList<Int>?
    ) {
        ConstantsAndStatics.cancelScheduledPeriodicWork(this)
        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        repeatDays?.sort()
        val alarmDateTime = ConstantsAndStatics.getAlarmDateTime(
            LocalDate.of(
                alarmEntity.alarmYear,
                alarmEntity.alarmMonth, alarmEntity.alarmDay
            ), LocalTime.of(
                alarmEntity.alarmHour,
                alarmEntity.alarmMinutes
            ), alarmEntity.isRepeatOn, repeatDays
        )

        // IMPORTANT:
        // The alarmModel object does NOT have an ID. So the ID has to be extracted after
        // adding the alarm to the database because the ID will be auto-generated.
        val alarmID: Int
        if (mode == MODE_ADD_NEW_ALARM) {
            val result: IntArray = homeViewModel.addAlarm(alarmEntity, repeatDays)
            alarmID = result[0]
//            recycler_view.adapter =
//                AlarmAdapter(homeViewModel.getAlarmDataArrayList()!!, this, this)
        } else {
            homeViewModel.toggleAlarmState(
                alarmEntity.alarmHour,
                alarmEntity.alarmMinutes,
                1
            )
//            recycler_view.adapter =
//                AlarmAdapter(homeViewModel.getAlarmDataArrayList()!!, this, this)
            alarmID = alarmEntity.alarmID
        }
        val intent = Intent(applicationContext, AlarmBroadcastReceiver::class.java)
        intent.action = ConstantsAndStatics.ACTION_DELIVER_ALARM
        intent.flags = Intent.FLAG_RECEIVER_FOREGROUND
        val data: Bundle = alarmEntity.alarmDetailsInABundle
        data.putIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS, repeatDays)
        data.remove(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID)
        data.putInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID, alarmID)
        intent.putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, data)
        val pendingIntent = PendingIntent.getBroadcast(applicationContext, alarmID, intent, PendingIntent.FLAG_IMMUTABLE)
        val zonedDateTime = ZonedDateTime.of(alarmDateTime.withSecond(0), ZoneId.systemDefault())
        alarmManager.setAlarmClock(
            AlarmClockInfo(
                zonedDateTime.toEpochSecond() * 1000,
                pendingIntent
            ), pendingIntent
        )
        enableOrDisableBroadCastReceiver(isToEnable = true)
        ConstantsAndStatics.schedulePeriodicWork(this)
        Toast.makeText(
            this, getString(
                R.string.toast_alarmSwitchedOn,
                QuirkyAlarmUtils.getDuration(
                    Duration.between(
                        ZonedDateTime.now(ZoneId.systemDefault()).withSecond(0), zonedDateTime
                    ), this
                )
            ), Toast.LENGTH_LONG
        ).show()
        initAlarmCount()
    }

    /**
     * Deletes or deactivates an alarm.
     * @param mode Can have only two values: [.MODE_DEACTIVATE_ONLY] or [.MODE_DELETE_ALARM].
     * @param hour The alarm hour.
     * @param mins The alarm minutes.
     */
    private fun deleteOrDeactivateAlarm(mode: Int, hour: Int, mins: Int) {
        ConstantsAndStatics.cancelScheduledPeriodicWork(this)

        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager

        val intent = Intent(applicationContext, AlarmBroadcastReceiver::class.java)
            .setAction(ConstantsAndStatics.ACTION_DELIVER_ALARM)
            .setFlags(Intent.FLAG_RECEIVER_FOREGROUND)

        val alarmID: Int = homeViewModel.getAlarmId(hour, mins)

        val pendingIntent = PendingIntent.getBroadcast(
            applicationContext,
            alarmID,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
        enableOrDisableBroadCastReceiver(isToEnable = false)

        ConstantsAndStatics.killServices(this, alarmID)
        val formatter: DateTimeFormatter = if (DateFormat.is24HourFormat(this)) {
            DateTimeFormatter.ofPattern("HH:mm")
        } else {
            DateTimeFormatter.ofPattern("hh:mm a")
        }
        val alarmTime = LocalTime.of(hour, mins)

        if (mode == MODE_DELETE_ALARM) {
            homeViewModel.removeAlarm(hour, mins)
            Log.d("TAG", "Step4==" + homeViewModel.getAlarmDataArrayList()!!.size)
//            recycler_view.adapter =
//                AlarmAdapter(homeViewModel.getAlarmDataArrayList()!!, this, this)
        } else {
            homeViewModel.toggleAlarmState(hour, mins, 0)
            Toast.makeText(
                this,
                getString(R.string.toast_alarmSwitchedOff, alarmTime.format(formatter)),
                Toast.LENGTH_LONG
            ).show()
        }
        ConstantsAndStatics.schedulePeriodicWork(this)
    }

    /**
     * This is written to enable disable broadcast receiver
     */
    private fun enableOrDisableBroadCastReceiver(isToEnable: Boolean) {
        val pm: PackageManager = applicationContext.packageManager
        val componentName = ComponentName(applicationContext, AlarmBroadcastReceiver::class.java)
        if (isToEnable) {
            pm.setComponentEnabledSetting(
                componentName, PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
        } else {
            pm.setComponentEnabledSetting(
                componentName, PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }

    override fun onAlarmToggle(alarmModel: AlarmData, alarmStatus: Boolean) {
        ConstantsAndStatics.killServices(
            this,
            homeViewModel.getAlarmId(
                alarmModel.alarmTime.hour,
                alarmModel.alarmTime.minute
            )
        )
        if (alarmStatus) {
            addOrActivateAlarm(
                MODE_ACTIVATE_EXISTING_ALARM,
                homeViewModel.getAlarmEntity(
                    alarmModel.alarmTime.hour,
                    alarmModel.alarmTime.minute
                ),
                homeViewModel.getRepeatDays(
                    alarmModel.alarmTime.hour,
                    alarmModel.alarmTime.minute
                )
            )
        } else {
            deleteOrDeactivateAlarm(
                MODE_DEACTIVATE_ONLY,
                alarmModel.alarmTime.hour,
                alarmModel.alarmTime.minute
            )
        }
        // Track events
        trackClickEventWithData(
            QuirkyAnalyticsEventsKey.ALARM_TOGGLE_STATUS,
            Gson().toJson(
                homeViewModel.getAlarmEntity(
                    alarmModel.alarmTime.hour,
                    alarmModel.alarmTime.minute
                )
            )
        )
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }

    override fun onAlarmItemClick(position: Int, hour: Int, mins: Int) {
        val handler: Handler = object : Handler(Looper.getMainLooper()) {
            override fun handleMessage(msg: Message) {
                val data = msg.data
                if (data.getBoolean(KEY_START_ACTIVITY)) {
                    val bundle = data.getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)!!
                    bundle.putIntegerArrayList(
                        ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS,
                        data.getIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS)
                    )
                    // Track events
                    trackClickEventWithData(
                        QuirkyAnalyticsEventsKey.ALARM_ITEM_SELECTION,
                        bundle.toString()
                    )
                    val intent = Intent(this@HomeActivity, SettingActivity::class.java)
                        .setAction(ConstantsAndStatics.ACTION_EXISTING_ALARM)
                        .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, bundle)
                    alarmItemClickLauncher.launch(intent)
                }
            }
        }

        val thread = Thread {
            Looper.prepare()
            val bundle = Bundle()
            val list: List<AlarmModel> = homeViewModel.getListOfAlarmEntity(hour, mins)
            for (entity in list) {
                bundle.putBundle(
                    ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS,
                    entity.alarmDetailsInABundle
                )
                bundle.putIntegerArrayList(
                    ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS,
                    ArrayList<Int?>(
                        homeViewModel.getAlarmRepeatDays(entity.alarmID)
                    )
                )
            }
            bundle.putBoolean(KEY_START_ACTIVITY, true)
            val message = Message.obtain()
            message.data = bundle
            handler.sendMessageAtFrontOfQueue(message)
        }
        thread.start()
    }

    override fun popupSnackBarForCompleteUpdate() {
        Snackbar.make(
            findViewById(R.id.activity_home),
            R.string.update_text,
            Snackbar.LENGTH_INDEFINITE
        ).apply {
            setAction(R.string.restart) { appUpdateManager?.completeUpdate() }
            setActionTextColor(resources.getColor(R.color.colorAccent))
            show()
        }
    }
}