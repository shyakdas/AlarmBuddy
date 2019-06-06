package com.quirkyalarm.dialog

import android.annotation.SuppressLint
import android.content.Context
import android.support.v7.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseDialogHelper

@SuppressLint("InflateParams")
class DeleteDialog(context: Context) : BaseDialogHelper(){

    //  Dialog view
    override val dialogView: View by lazy {
        LayoutInflater.from(context).inflate(R.layout.dialog_delete, null)
    }

    override val builder: AlertDialog.Builder = AlertDialog.Builder(context).setView(dialogView)

    //  Done Icon
    private val doneIcon: TextView by lazy {
        dialogView.findViewById<TextView>(R.id.delete_button)
    }

    //  Close Icon
    private val closeIcon: TextView by lazy {
        dialogView.findViewById<TextView>(R.id.cancel_button)
    }

    //  CloseIconClickListener with Listener
    fun closeIconClickListener(func: (() -> Unit)? = null) =
        with(closeIcon) {
            setClickListenerToDialogIcon(func)
        }

    //  DoneIconClickListener with Listener
    fun doneIconClickListener(func: (() -> Unit)? = null) =
        with(doneIcon) {
            setClickListenerToDialogIcon(func)
        }

    //  View click listener as extension function
    private fun View.setClickListenerToDialogIcon(func: (() -> Unit)?) =
        setOnClickListener {
            func?.invoke()
            dialog?.dismiss()
        }
}