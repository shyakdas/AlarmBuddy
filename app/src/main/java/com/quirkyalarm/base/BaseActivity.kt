package com.quirkyalarm.base

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction


abstract class BaseActivity(int: Int) : AppCompatActivity(int) {
    private val fragmentTransaction: FragmentTransaction = supportFragmentManager.beginTransaction()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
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