package com.quirkyalarm.base

import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.support.v7.app.AppCompatActivity
import android.view.View


abstract class BaseActivity : AppCompatActivity() {

    private val fragmentManager = supportFragmentManager.beginTransaction()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
}