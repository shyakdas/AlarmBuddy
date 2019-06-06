package com.quirkyalarm.base

import android.app.Activity
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import android.view.View
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.dialog.*


abstract class BaseActivity : AppCompatActivity() {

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
     * Higher order function in kotlin, which will show a Label Alert Dialog
     */
    inline fun Activity.showLabelAlertDialog(func: AddLabelDialog.() -> Unit): AlertDialog =
        AddLabelDialog(this).apply {
            func()
        }.create()

    /**
     * Higher order function in kotlin, which will show a Delete Alert Dialog
     */
    inline fun Activity.showDeleteAlertDialog(func: DeleteDialog.() -> Unit): AlertDialog =
        DeleteDialog(this).apply {
            func()
        }.create()

    /**
     * Higher order function in kotlin, which will show a Repeat Alert Dialog
     */
    inline fun Activity.showRepeatAlertDialog(func: RepeatDialog.() -> Unit): AlertDialog =
        RepeatDialog(this).apply {
            func()
        }.create()

    /**
     * Higher order function in kotlin, which will show a Save Alarm Alert Dialog
     */
    inline fun Activity.showSaveAlertDialog(func: SaveAlarmDialog.() -> Unit): AlertDialog =
        SaveAlarmDialog(this).apply {
            func()
        }.create()

    /**
     * Higher order function in kotlin, which will show a Snooze Alert Dialog
     */
    inline fun Activity.showSnoozeAlertDialog(func: SnoozeDialog.() -> Unit): AlertDialog =
        SnoozeDialog(this).apply {
            func()
        }.create()
}