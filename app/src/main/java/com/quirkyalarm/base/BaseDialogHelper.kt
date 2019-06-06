package com.quirkyalarm.base

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import android.view.View

abstract class BaseDialogHelper: AppCompatActivity() {

    abstract val dialogView: View
    abstract val builder: AlertDialog.Builder

    //  Required boolean
    open var cancelable: Boolean = true
    open var isBackGroundTransparent: Boolean = false

    //  Dialog
    open var dialog: AlertDialog? = null

    //  Dialog create
    open fun create(): AlertDialog {
        dialog = builder
            .setCancelable(cancelable)
            .create()

        //  Very much needed for customised dialogs
        if (isBackGroundTransparent)
            dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.WHITE))

        return dialog!!
    }

    //  Cancel listener
    open fun onCancelListener(func: () -> Unit): AlertDialog.Builder? =
        builder.setOnCancelListener {
            func()
        }
}