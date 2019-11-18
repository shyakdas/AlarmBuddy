package com.quirkyalarm.base

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.quirkyalarm.R
import com.quirkyalarm.listener.OnDialogClickListener
import com.quirkyalarm.utils.CustomDialog
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOTIFICATION_OPTION
import kotlinx.android.synthetic.main.alarm_empty_state.view.*


abstract class BaseActivity : AppCompatActivity(), OnDialogClickListener {
    private val fragmentTransaction: FragmentTransaction = supportFragmentManager.beginTransaction()
    private var customDialog: CustomDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initDialogs()
    }

    /**
     * To visible the View, use this method
     */

    fun viewVisibilityIsVisible(view: View) {
        view.visibility = View.VISIBLE
    }

    /**
     * To gone the View, use this method
     */

    fun viewVisibilityGone(view: View) {
        view.visibility = View.GONE
    }

    /**
     * Before create a dialog fragment, we are checking the fragment object is there or not,
     * If previous dialog is there, remove the fragment and add a new Dialog Fragment
     */
    fun confirmDialog(fragmentByTag: String) {
        val prefDialog = supportFragmentManager.findFragmentByTag(fragmentByTag)
        if (prefDialog != null) fragmentTransaction.remove(prefDialog)
        fragmentTransaction.addToBackStack(null)
    }

    fun addFragment(id: Int, fragment: Fragment) {
        val prefDialog = supportFragmentManager.findFragmentByTag(NOTIFICATION_OPTION)
        if (prefDialog != null) fragmentTransaction.remove(prefDialog)
        fragmentTransaction.replace(id, fragment, NOTIFICATION_OPTION)
        fragmentTransaction.commitAllowingStateLoss()
    }

    private fun initDialogs() {
        customDialog = CustomDialog(this, this)
    }
}