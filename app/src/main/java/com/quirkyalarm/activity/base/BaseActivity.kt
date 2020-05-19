package com.quirkyalarm.activity.base

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import com.quirkyalarm.listener.OnDialogClickListener
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOTIFICATION_OPTION


abstract class BaseActivity(int: Int) : AppCompatActivity(int), OnDialogClickListener {
    private val fragmentTransaction: FragmentTransaction = supportFragmentManager.beginTransaction()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initViewModel()
    }

    abstract fun initViewModel();

    open fun initView() {
        // Child class will handle this method
    }

    fun viewVisibilityIsVisible(view: View) {
        view.visibility = View.VISIBLE
    }

    fun viewVisibilityGone(view: View) {
        view.visibility = View.GONE
    }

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
}