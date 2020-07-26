package com.quirkyalarm.activity.home

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.DialogInterface
import android.content.Intent
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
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
import com.quirkyalarm.activity.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.*
import com.quirkyalarm.viewmodel.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.viewmodel.home.HomeViewModel
import kotlinx.android.synthetic.main.activity_home.*

open class BaseHomeActivity : BaseActivity(R.layout.activity_home), View.OnClickListener {
    open val fragmentManager = supportFragmentManager
    open var isPopUpVisible = false
    open lateinit var alarmList: ArrayList<AlarmModel>
    lateinit var homeViewModel: HomeViewModel
    lateinit var alarmSettingViewModel: AlarmSettingViewModel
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
        homeViewModel.initFireBaseRemoteConfig()
        initRemoteConfig()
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

    override fun initViewModel() {
        homeViewModel =
            ViewModelProvider(this, defaultViewModelProviderFactory).get(HomeViewModel::class.java)
        alarmSettingViewModel = ViewModelProvider(
            this,
            defaultViewModelProviderFactory
        ).get(AlarmSettingViewModel::class.java)
    }

    private fun initRemoteConfig() {
        homeViewModel.fireBaseRemoteData.observe(this, Observer { remoteAppVersion ->
            checkForUpdate(remoteAppVersion)
        })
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

    private fun checkForUpdate(latestAppVersion: Int) {
        if (latestAppVersion > QuirkyAlarmUtils.getInstance().getVersionCode(this)) {
            AlertDialog.Builder(this).setTitle(getString(R.string.update_app_title))
                .setMessage(getString(R.string.update_app_message))
                .setPositiveButton(
                    getString(R.string.ok)
                ) { _, _ ->
                    QuirkyAlarmUtils.getInstance().navigateToPlayStore(this)
                }.setCancelable(false).show()
        }
    }

    override fun initAlarmManager() {

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == QuirkyAlarmConstant.ACTION_MANAGE_OVERLAY_PERMISSION_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(this)) {
                    SharedPreferenceUtils.getInstance(this)
                        ?.setValue(QuirkyAlarmConstant.DRAW_OVER_APPS, false)
                    showPermissionAlertForAndroidX(true)
                } else {
                    SharedPreferenceUtils.getInstance(this)
                        ?.setValue(QuirkyAlarmConstant.DRAW_OVER_APPS, true)
                }
            }
        }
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

    override fun onResume() {
        super.onResume()
        // Android 10 Permission
        //  specificAndroid10Permission()
        // MI Permission
        //   autoStartPermissionForMIDevices()
        // Check for PlayStore Update
        checkPlayStoreUpdate()
    }

    private fun specificAndroid10Permission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val isAndroidXPermissionEnabled: Boolean? = SharedPreferenceUtils.getInstance(this)
                ?.getBoolanValue(QuirkyAlarmConstant.DRAW_OVER_APPS, false)

            if (isAndroidXPermissionEnabled == null || !isAndroidXPermissionEnabled) {
                showPermissionAlertForAndroidX(true)
            } else {
                showPermissionAlertForAndroidX(false)
            }
        }
    }

    private fun autoStartPermissionForMIDevices() {
        if (isMiDevice()) {
            val isAutoStartPermissionEnabled: Boolean? = SharedPreferenceUtils.getInstance(this)
                ?.getBoolanValue(QuirkyAlarmConstant.AUTO_START, false)

            if (isAutoStartPermissionEnabled == null || !isAutoStartPermissionEnabled) {
                showPermissionAlertForAutoStartInMI()
            } else {
                displayPopUpWindowPermissionForMIDevices()
            }
        }
    }

    private fun isMiDevice(): Boolean {
        val manufacturer = "xiaomi"
        if (manufacturer.equals(Build.MANUFACTURER, ignoreCase = true)) {
            return true
        }
        return false
    }

    private fun displayPopUpWindowPermissionForMIDevices() {
        if (isMiDevice()) {
            val isDisplayPopUpWindow: Boolean? = SharedPreferenceUtils.getInstance(this)
                ?.getBoolanValue(QuirkyAlarmConstant.DISPLAY_POP_UP_WINDOW, false)

            if (isDisplayPopUpWindow == null || !isDisplayPopUpWindow) {
                showPermissionAlertForDisplayPopWindow()
            }
        }
    }

    private fun showPermissionAlertForDisplayPopWindow() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.permission_alert_dialog_title))
        builder.setMessage(getString(R.string.display_pop_up_window_message))
        builder.setCancelable(false)
        builder.setPositiveButton(getString(R.string.setting)) { _, _ ->
            enableDisplayPopUpWindow()
        }
        val alert = builder.create()
        alert.show()
        val messageView = alert.findViewById<TextView>(android.R.id.message)
        val mPositiveButton: Button = alert.getButton(DialogInterface.BUTTON_POSITIVE)
        mPositiveButton.setTextColor(ContextCompat.getColor(this, R.color.colorAccent))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mPositiveButton.typeface = resources.getFont(R.font.proza_libre_semi_bold)
            messageView.typeface = resources.getFont(R.font.open_sans_semi_bold)
        }
    }

    private fun enableDisplayPopUpWindow() {
        SharedPreferenceUtils.getInstance(this)
            ?.setValue(QuirkyAlarmConstant.DISPLAY_POP_UP_WINDOW, true)
        val intent = Intent("miui.intent.action.APP_PERM_EDITOR")
        intent.setClassName(
            "com.miui.securitycenter",
            "com.miui.permcenter.permissions.PermissionsEditorActivity"
        )
        intent.putExtra("extra_pkgname", packageName)
        startActivity(intent)
    }

    private fun showPermissionAlertForAutoStartInMI() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.permission_alert_dialog_title))
        builder.setMessage(getString(R.string.auto_start_permission_message))
        builder.setCancelable(false)
        builder.setPositiveButton(getString(R.string.setting)) { _, _ ->
            enableAutoStartActivity()
        }
        val alert = builder.create()
        alert.show()
        val messageView = alert.findViewById<TextView>(android.R.id.message)
        val mPositiveButton: Button = alert.getButton(DialogInterface.BUTTON_POSITIVE)
        mPositiveButton.setTextColor(ContextCompat.getColor(this, R.color.colorAccent))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mPositiveButton.typeface = resources.getFont(R.font.proza_libre_semi_bold)
            messageView.typeface = resources.getFont(R.font.open_sans_semi_bold)
        }
    }

    private fun enableAutoStartActivity() {
        SharedPreferenceUtils.getInstance(this)?.setValue(QuirkyAlarmConstant.AUTO_START, true)
        //this will open auto start screen where user can enable permission for your app
        val intent1 = Intent()
        intent1.component = ComponentName(
            "com.miui.securitycenter",
            "com.miui.permcenter.autostart.AutoStartManagementActivity"
        )
        startActivity(intent1)
    }

    private fun checkPlayStoreUpdate() {
        appUpdateManager
            .appUpdateInfo
            .addOnSuccessListener { appUpdateInfo ->

                // If the update is downloaded but not installed,
                // notify the user to complete the update.
                if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                    popupSnackBarForCompleteUpdate()
                }

                //Check if Immediate update is required
                try {
                    if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                        // If an in-app update is already running, resume the update.
                        appUpdateManager.startUpdateFlowForResult(
                            appUpdateInfo,
                            AppUpdateType.IMMEDIATE,
                            this,
                            QuirkyAlarmConstant.APP_UPDATE_REQUEST_CODE
                        )
                    }
                } catch (e: IntentSender.SendIntentException) {
                    e.printStackTrace()
                }
            }
    }

    private fun showPermissionAlertForAndroidX(isToShow: Boolean) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.permission_alert_dialog_title))
        builder.setMessage(getString(R.string.permission_alert_dialog_message))
        builder.setCancelable(false)
        builder.setPositiveButton(getString(R.string.setting)) { _, _ ->
            requestAppOverLayPermission()
        }
        val alert = builder.create()
        if (isToShow) {
            alert.show()
            val messageView = alert.findViewById<TextView>(android.R.id.message)
            val mPositiveButton: Button = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            mPositiveButton.setTextColor(ContextCompat.getColor(this, R.color.colorAccent))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mPositiveButton.typeface = resources.getFont(R.font.proza_libre_semi_bold)
                messageView.typeface = resources.getFont(R.font.open_sans_semi_bold)
            }
        } else {
            alert.dismiss()
        }
    }

    private fun requestAppOverLayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Show alert dialog to the user saying a separate permission is needed
            // Launch the settings activity if the user prefers
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + this.packageName)
            )
            startActivityForResult(
                intent,
                QuirkyAlarmConstant.ACTION_MANAGE_OVERLAY_PERMISSION_REQUEST_CODE
            )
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
        homeViewModel.addAlarmClickLogEvent()
        val intent = Intent(this, AlarmSettingActivity::class.java)
        startActivityForResult(intent, QuirkyAlarmConstant.ALARM_SAVED)
    }
}