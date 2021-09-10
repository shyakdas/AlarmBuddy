package com.quirkyalarm.screens.home.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.screens.alarmsettings.activity.SettingActivity
import com.quirkyalarm.screens.home.viewmodel.HomeViewModel
import com.quirkyalarm.utils.BottomOffsetDecoration
import com.quirkyalarm.utils.ConstantsAndStatics
import kotlinx.android.synthetic.main.activity_home.*
import java.util.*
import kotlin.collections.ArrayList

open class BaseHomeActivity : BaseActivity(R.layout.activity_home), View.OnClickListener {
    open var isPopUpVisible = false
    open lateinit var alarmList: ArrayList<AlarmModel>
    val homeViewModel by viewModels<HomeViewModel> { defaultViewModelProviderFactory }

    companion object {
        const val MODE_ADD_NEW_ALARM = 103
        const val MODE_ACTIVATE_EXISTING_ALARM = 604
        const val MODE_DELETE_ALARM = 504
        const val MODE_DEACTIVATE_ONLY = 509
    }

    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent: Intent? = result.data
                intent?.let {
                    //      initAlarmData(intent)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
    }

    override fun initView() {
        add_alarm.setOnClickListener(this)
        recycler_view.layoutManager = LinearLayoutManager(this)
        val offsetPx = resources.getDimension(R.dimen.dp_60)
        val bottomOffsetDecoration = BottomOffsetDecoration(offsetPx.toInt())
        recycler_view.addItemDecoration(bottomOffsetDecoration)
        setSupportActionBar(findViewById(R.id.toolbar))
        alarmList = ArrayList()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_alarm -> {
                navigateToAlarmSetting()
            }
        }
    }

    private fun navigateToAlarmSetting() {
        val intent = Intent(this, SettingActivity::class.java)
        intent.action = ConstantsAndStatics.ACTION_NEW_ALARM
        launcher.launch(intent)
    }

//    private fun initAlarmData(intent: Intent) {
//        val data = Objects.requireNonNull(intent.extras)!!
//            .getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)!!
//        if (homeViewModel.getAlarmId(
//                alarmDatabase, data!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
//                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE)) !== 0) {
//            deleteOrDeactivateAlarm(
//                MODE_DELETE_ALARM,
//                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
//                data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE)
//            )
//        }
//        val alarmEntity = AlarmModel(
//            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
//            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE),
//            true,
//            data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_SNOOZE_ON),
//            data.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS),
//            data.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_FREQUENCY),
//            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME),
//            data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON),
//            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE),
//            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_DAY),
//            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MONTH),
//            data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_YEAR),
//            data.getParcelable(ConstantsAndStatics.BUNDLE_KEY_ALARM_TONE_URI),
//            data.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE),
//            data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_HAS_USER_CHOSEN_DATE), 0
//        )
//        addOrActivateAlarm(
//            MODE_ADD_NEW_ALARM,
//            alarmEntity,
//            data.getIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS)
//        )
//    }
}