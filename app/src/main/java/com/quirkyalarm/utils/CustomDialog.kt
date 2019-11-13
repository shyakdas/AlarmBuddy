package com.quirkyalarm.utils

import android.R
import android.content.Context
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.view.ContextThemeWrapper
import com.quirkyalarm.listener.OnDialogClickListener

class CustomDialog(context: Context, dialogClickListener: OnDialogClickListener) {
    private var mAlertDialog: AlertDialog? = null
    private var dialogClickListener: OnDialogClickListener
    private var builder: AlertDialog.Builder? = null
    private var mContext: Context
    private var isShowing: Boolean = false

    init {
        isShowing = false
        mContext = context
        this.dialogClickListener = dialogClickListener
    }

    private fun initBuilder() {
        isShowing = true
        builder = null
        builder = AlertDialog.Builder(ContextThemeWrapper(mContext, R.style.Theme_Dialog))
    }

    fun showConfirmDialog(title: String, message: String, positive: String, negative: String) {
        initBuilder()
        builder?.setTitle(title)
        builder?.setMessage(message)
        builder?.setCancelable(true)
        builder?.setPositiveButton(positive) { _, _ ->
            isShowing = false
            mAlertDialog?.dismiss()
            dialogClickListener.onPositiveButtonClick()
        }
        if (negative.isNotEmpty()) {
            builder?.setNegativeButton(negative) { _, _ ->
                isShowing = false
                mAlertDialog?.dismiss()
            }
        }
        mAlertDialog = builder?.create()
        mAlertDialog?.show()
    }
}