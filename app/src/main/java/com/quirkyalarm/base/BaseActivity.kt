package com.quirkyalarm.base

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.tasks.Task
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.quirkyalarm.BuildConfig
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.QuirkyAlarmUtils
import com.quirkyalarm.utils.QuirkyAmplitudeAnalytics
import com.quirkyalarm.utils.SharedPreferenceUtils

/**
 * This the base class of the activity
 * All the activity class should extend this class
 * All the common method should placed it here
 */
abstract class BaseActivity(int: Int) : AppCompatActivity(int) {

    private val fragmentTransaction: FragmentTransaction = supportFragmentManager.beginTransaction()
    private var reviewManager: ReviewManager? = null
    var appUpdateManager: AppUpdateManager? = null
    private var installStateUpdatedListener: InstallStateUpdatedListener =
        object : InstallStateUpdatedListener {
            override fun onStateUpdate(state: InstallState) {
                when {
                    state.installStatus() == InstallStatus.DOWNLOADED -> {
                        //CHECK THIS if AppUpdateType.FLEXIBLE, otherwise you can skip
                        popupSnackBarForCompleteUpdate()
                    }

                    state.installStatus() == InstallStatus.INSTALLED -> {
                        appUpdateManager?.unregisterListener(this)
                    }

                    else -> {
                        Log.i("TAG", "InstallStateUpdatedListener: state: " + state.installStatus())
                    }
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        if (!BuildConfig.DEBUG) {
            initCheckForUpdate()
            initInAppUpdate()
        }
    }

    /**
     * This method will responsible to update the app
     * Here we are using Flexible update,
     * In Flexible update, play store will not restart the app automatically
     */
    private fun initInAppUpdate() {
        appUpdateManager = AppUpdateManagerFactory.create(this)
        appUpdateManager?.registerListener(installStateUpdatedListener)
        appUpdateManager?.appUpdateInfo?.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            ) {
                // Request the update.
                appUpdateManager?.startUpdateFlowForResult(
                    // Pass the intent that is returned by 'getAppUpdateInfo()'.
                    appUpdateInfo,
                    // Or 'AppUpdateType.FLEXIBLE' for flexible updates.
                    AppUpdateType.FLEXIBLE,
                    // The current activity making the update request.
                    this,
                    // Include a request code to later monitor this update request.
                    1001
                )
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001) {
            if (requestCode != RESULT_OK) {
                Log.e("TAG", "Update flow failed! Result code: $resultCode")
                // If the update is cancelled or fails,
                // you can request to start the update again.
            }
        }
    }

    open fun popupSnackBarForCompleteUpdate() {
        // Child class will implement this method
    }

    override fun onStop() {
        super.onStop()
        appUpdateManager?.unregisterListener(installStateUpdatedListener);
    }

    /**
     * This function will help to fetch the latest version of the app by remote config
     * In case of force update we can handle it by remote config
     * Remote config has two values
     * 1. min_version_of_app
     * 2. max_version_of_app
     *
     * To force update the user, change the min version of the app from firebase
     * We have added remote_config_defaults to set the default values
     */
    private fun initCheckForUpdate() {
        val appVersion: String = QuirkyAlarmUtils.getAppVersion(this)
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        val minVersion = remoteConfig.getString("latest_version_of_app")
        if (!TextUtils.isEmpty(minVersion) && !TextUtils.isEmpty(appVersion) && QuirkyAlarmUtils.checkMandateVersionApplicable(
                QuirkyAlarmUtils.getAppVersionWithoutAlphaNumeric(minVersion),
                QuirkyAlarmUtils.getAppVersionWithoutAlphaNumeric(appVersion)
            )
        ) {
            QuirkyAlarmUtils.onUpdateNeeded(this)
        }
    }

    /**
     * This method is responsible to display In App Review
     * Trigger this method to popup the dialog for users to rate the application
     *
     * As per the business logic, once user creates 5 alarm first time, we are going to display
     * this popup,
     * Once user done all the action this popup will never displayed
     */
    open fun showRateApp() {
        val sharedPreferenceUtils = SharedPreferenceUtils.getInstance(this)
        sharedPreferenceUtils?.let {
            if (!it.getBoolanValue(ConstantsAndStatics.PLAY_STORE_REVIEW, false)) {
                initPlayStoreReview()
                val request: Task<ReviewInfo> = reviewManager!!.requestReviewFlow()
                request.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // Getting the ReviewInfo object
                        val reviewInfo: ReviewInfo = task.result
                        val flow: Task<Void> = reviewManager!!.launchReviewFlow(this, reviewInfo)
                        flow.addOnCompleteListener {
                            // On Complete this task, user should not get the popup again
                            // As per the logic first time user will get this popup
                            // To handle this business logic we need to store it into share pref
                            sharedPreferenceUtils.setValue(
                                ConstantsAndStatics.PLAY_STORE_REVIEW,
                                true
                            )
                        }
                    }
                }
            }
        }
    }

    private fun initPlayStoreReview() {
        reviewManager = ReviewManagerFactory.create(this)
    }

    open fun initView() {
        // Child class will handle this method
    }

    fun viewVisibilityGone(view: View) {
        view.visibility = View.GONE
    }

    fun confirmDialog(fragmentByTag: String) {
        val prefDialog = supportFragmentManager.findFragmentByTag(fragmentByTag)
        if (prefDialog != null) fragmentTransaction.remove(prefDialog)
        fragmentTransaction.addToBackStack(null)
    }

    fun trackClickEvent(eventType: String) {
        QuirkyAmplitudeAnalytics.trackOnClickEvent(application, eventType)
    }

    fun trackClickEventWithData(eventType: String, eventValue: String) {
        QuirkyAmplitudeAnalytics.trackDataClickEvent(application, eventType, eventValue)
    }
}