package com.quirkyalarm.base

import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentTransaction
import android.support.v7.app.AppCompatActivity
import android.view.View
import com.quirkyalarm.listener.OnDialogClickListener
import com.quirkyalarm.utils.CustomDialog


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
    fun removeFragment(fragmentByTag: String) {
        val prefDialog = supportFragmentManager.findFragmentByTag(fragmentByTag)
        if (prefDialog != null) fragmentTransaction.remove(prefDialog)
        fragmentTransaction.addToBackStack(null)
    }

    fun addFragment(id: Int, fragment: Fragment) {
        fragmentTransaction.replace(id, fragment)
        fragmentTransaction.commitAllowingStateLoss()
    }

    private fun initDialogs() {
        customDialog = CustomDialog(this, this)
    }
}