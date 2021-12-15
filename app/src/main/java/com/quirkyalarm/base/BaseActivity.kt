package com.quirkyalarm.base

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.tasks.Task
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.SharedPreferenceUtils

/**
 * This the base class of the activity
 * All the activity class should extend this class
 * All the common method should placed it here
 */
abstract class BaseActivity(int: Int) : AppCompatActivity(int) {

    private val fragmentTransaction: FragmentTransaction = supportFragmentManager.beginTransaction()
    private var reviewManager: ReviewManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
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
}