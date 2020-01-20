package com.quirkyalarm.home

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.quirkyalarm.BuildConfig
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.alarmsetting.UpdateAlarmSettingActivity
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.privacy.PrivacyActivity
import com.quirkyalarm.rateus.RateUsPopUp
import com.quirkyalarm.utils.BottomOffsetDecoration
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_ITEM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SHOW_POP_UP_COUNT
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.VERSION_CODE_KEY
import com.quirkyalarm.utils.QuirkyAlarmManager
import com.quirkyalarm.utils.QuirkyAlarmUtilsUtils
import kotlinx.android.synthetic.main.activity_home.*
import kotlinx.android.synthetic.main.alarm_empty_state.*


class HomeActivity : BaseActivity(), View.OnClickListener, ItemClickListener, AlarmListener {
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var alarmList: ArrayList<AlarmModel>
    private val fragmentManager = supportFragmentManager
    private var isPopUpVisible = false
    private var mFireBaseRemoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
    private var fireBaseDefaultMap: HashMap<String, Any>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        initView()
        initViewModel()
        initThemeData()
        initDifficultyData()
        initData()
        initFireBaseRemoteConfig()
    }

    private fun initFireBaseRemoteConfig() {
        fireBaseDefaultMap = HashMap()
        fireBaseDefaultMap!![VERSION_CODE_KEY] =
            mFireBaseRemoteConfig.setDefaults(fireBaseDefaultMap!!)
        mFireBaseRemoteConfig.setConfigSettings(
            FirebaseRemoteConfigSettings.Builder().setDeveloperModeEnabled(BuildConfig.DEBUG)
                .build()
        )
        mFireBaseRemoteConfig.fetch()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    mFireBaseRemoteConfig.activateFetched()
                    checkForUpdate()
                }
            }
    }

    private fun checkForUpdate() {
        val latestAppVersion = mFireBaseRemoteConfig.getDouble(VERSION_CODE_KEY).toInt()
        if (latestAppVersion > QuirkyAlarmUtilsUtils.getVersionCode(this)) {
            AlertDialog.Builder(this).setTitle(getString(R.string.update_app_title))
                .setMessage(getString(R.string.update_app_message))
                .setPositiveButton(
                    getString(R.string.ok)
                ) { _, _ ->
                    QuirkyAlarmUtilsUtils.navigateToPlayStore(this)
                }.setCancelable(false).show()
        }
    }

    private fun initView() {
        add_alarm.setOnClickListener(this)
        recycler_view.layoutManager = LinearLayoutManager(this)
        val offsetPx = resources.getDimension(R.dimen.dp_60)
        val bottomOffsetDecoration = BottomOffsetDecoration(offsetPx.toInt())
        recycler_view.addItemDecoration(bottomOffsetDecoration)
        setSupportActionBar(findViewById(R.id.toolbar))
        alarmList = ArrayList()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.home_option_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.rate_us -> {
                QuirkyAlarmUtilsUtils.navigateToPlayStore(this)
                return true
            }
            R.id.privacy_policy -> {
                navigateToPrivacy()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun navigateToPrivacy() {
        val intent = Intent(this, PrivacyActivity::class.java)
        startActivity(intent)
    }

    private fun initViewModel() {
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
        alarmSettingViewModel = ViewModelProviders.of(this).get(AlarmSettingViewModel::class.java)
    }

    private fun initData() {
        homeViewModel.initAlarmData().observe(this, Observer<List<AlarmModel>> { mAlarmList ->
            if (mAlarmList.isEmpty()) {
                viewVisibilityIsVisible(alarm_empty_state)
                Glide.with(this).asGif().load(R.drawable.empty_state)
                    .into(empty_image)
            } else {
                alarmList = mAlarmList as ArrayList<AlarmModel>
                viewVisibilityGone(alarm_empty_state)
                recycler_view.adapter = AlarmAdapter(mAlarmList, this, this, this)
                showRateUsPopUp()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        showRateUsPopUp()
    }

    private fun showRateUsPopUp() {
        if (alarmList.size == SHOW_POP_UP_COUNT) {
            if (!QuirkyAlarmUtilsUtils.isUserRated(this) && !isPopUpVisible) {
                isPopUpVisible = true
                initToRateUs()
            }
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_alarm -> {
                navigateToAlarmSetting()
            }
        }
    }

    private fun initThemeData() {
        homeViewModel.initThemeData()
    }

    private fun initDifficultyData() {
        homeViewModel.initDifficultyData()
    }

    private fun navigateToAlarmSetting() {
        val intent = Intent(this, AlarmSettingActivity::class.java)
        startActivity(intent)
    }

    override fun onItemClick(position: Int) {
        if (position >= 0 && position < alarmList.size) {
            val intent = Intent(this, UpdateAlarmSettingActivity::class.java)
            intent.putExtra(IS_ALARM_ITEM, true)
            intent.putExtra(ALARM_KEY, alarmList[position])
            startActivity(intent)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }

    override fun initAlarmManager() {
    }

    override fun onAlarmToogle(alarmModel: AlarmModel) {
        if (alarmModel.mAlarmStatus) {
            homeViewModel.updateAlarmStatus(alarmModel.alarm_time_millis, true)
            QuirkyAlarmManager.setAlarmManager(applicationContext, alarmModel)
        } else {
            homeViewModel.updateAlarmStatus(alarmModel.alarm_time_millis, false)
            QuirkyAlarmManager.cancelAlarmManager(this, alarmModel)
        }
    }

    private fun initToRateUs() {
        val alarmLabelDialogFragment = RateUsPopUp()
        alarmLabelDialogFragment.newInstance(alarmSettingViewModel, "")
        alarmLabelDialogFragment.show(fragmentManager, getString(R.string.alarm_label_dialog))
    }
}