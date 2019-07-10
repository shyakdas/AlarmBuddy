package com.quirkyalarm.base

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.view.View
import com.quirkyalarm.listener.OnDialogClickListener
import com.quirkyalarm.utils.CustomDialog


abstract class BaseActivity : AppCompatActivity(), OnDialogClickListener {

    private val fragmentManager = supportFragmentManager.beginTransaction()
    private lateinit var alertDialogListener: OnDialogClickListener
    protected var customDialog: CustomDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initDialogs()
    }

    /**
     * To invisible the View, use this method
     */

    fun viewVisibilityInvisible(view: View) {
        view.visibility = View.INVISIBLE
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
        if (prefDialog != null) fragmentManager.remove(prefDialog)
        fragmentManager.addToBackStack(null)
    }

    protected fun initDialogs() {
        customDialog = CustomDialog(this, this)
    }

    fun showConfirmDialog(title: String, message: String, positive: String, negative: String) {
        customDialog?.showConfirmDialog(title, message, positive, negative);
    }
}