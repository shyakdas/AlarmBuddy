package com.quirkyalarm.screens.home.activity

import android.app.Activity
import android.content.Intent
import android.content.IntentSender
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.screens.alarmsettings.activity.AlarmSettingActivity
import com.quirkyalarm.screens.alarmsettings.activity.BaseAlarmSettingActivity
import com.quirkyalarm.utils.BottomOffsetDecoration
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyCustomToast
import kotlinx.android.synthetic.main.activity_home.*

open class BaseHomeActivity : BaseActivity(R.layout.activity_home), View.OnClickListener {
    open var isPopUpVisible = false
    open lateinit var alarmList: ArrayList<AlarmModel>
    private val appUpdateManager: AppUpdateManager by lazy { AppUpdateManagerFactory.create(this) }
    private val appUpdatedListener: InstallStateUpdatedListener by lazy {
        object : InstallStateUpdatedListener {
            override fun onStateUpdate(installState: InstallState) {
                when {
                    installState.installStatus() == InstallStatus.DOWNLOADED -> popupSnackBarForCompleteUpdate()
                    installState.installStatus() == InstallStatus.INSTALLED -> appUpdateManager.unregisterListener(
                        this
                    )
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        checkForAppUpdate()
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

    private fun popupSnackBarForCompleteUpdate() {
        val snackBar = Snackbar.make(
            findViewById(R.id.activity_home),
            "An update has just been downloaded.",
            Snackbar.LENGTH_INDEFINITE
        )
        snackBar.setAction("RESTART") { appUpdateManager.completeUpdate() }
        snackBar.setActionTextColor(ContextCompat.getColor(this, R.color.colorAccent))
        snackBar.show()
    }

    private fun checkForAppUpdate() {
        // Returns an intent object that you use to check for an update.
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        // Checks that the platform will allow the specified type of update.
        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && appUpdateInfo.isUpdateTypeAllowed(
                    AppUpdateType.FLEXIBLE
                )
            ) {
                // Request the update.
                try {
                    val installType = when {
                        appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
                        appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
                        else -> null
                    }
                    if (installType == AppUpdateType.FLEXIBLE) appUpdateManager.registerListener(
                        appUpdatedListener
                    )

                    appUpdateManager.startUpdateFlowForResult(
                        appUpdateInfo,
                        installType!!,
                        this,
                        QuirkyAlarmConstant.APP_UPDATE_REQUEST_CODE
                    )
                } catch (e: IntentSender.SendIntentException) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == QuirkyAlarmConstant.APP_UPDATE_REQUEST_CODE) {
            when {
                resultCode != Activity.RESULT_OK -> {
                    Toast.makeText(
                        this,
                        "App Update failed, please try again on the next app launch.",
                        Toast.LENGTH_SHORT
                    )
                        .show()
                }
                resultCode == ActivityResult.RESULT_IN_APP_UPDATE_FAILED -> {
                    Toast.makeText(
                        this,
                        "App Update failed, please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        if (resultCode == QuirkyAlarmConstant.ALARM_SAVED) {
            QuirkyCustomToast.initToast(this)
            QuirkyCustomToast.infoToast(this, getString(R.string.alarm_saved))
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_alarm -> {
                navigateToAlarmSetting()
            }
        }
    }

    private fun navigateToAlarmSetting() {
        val intent = Intent(this, AlarmSettingActivity::class.java)
        startActivityForResult(intent, QuirkyAlarmConstant.ALARM_SAVED)
    }
}