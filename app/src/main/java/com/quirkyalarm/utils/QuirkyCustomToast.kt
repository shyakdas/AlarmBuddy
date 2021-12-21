package com.quirkyalarm.utils

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.widget.Toast
import com.quirkyalarm.R
import kotlinx.android.synthetic.main.custom_toast_layout.view.*

/**
 * This is the QuirkyCustom Toast,
 * This is being using in NotificationActivity
 */
class QuirkyCustomToast {

    companion object {
        private const val GRAVITY_BOTTOM = 80
        private var layoutInflater: LayoutInflater? = null
        private var toast: Toast? = null

        fun initToast(activity: Context) {
            if (toast == null) {
                toast = Toast(activity)
            }
        }

        fun infoToast(context: Activity, message: String) {
            layoutInflater = LayoutInflater.from(context)
            val layout = layoutInflater?.inflate(
                R.layout.custom_toast_layout,
                (context).findViewById(R.id.custom_toast_layout)
            )
            layout?.custom_toast_message?.setTextColor(Color.WHITE)
            layout?.custom_toast_message?.text = message
            toast?.duration = Toast.LENGTH_SHORT
            toast?.setGravity(GRAVITY_BOTTOM, 0, 20)
            toast?.view = layout
            toast?.show()
        }

        fun cancelAllToast() {
            toast?.cancel()
            toast = null
        }
    }
}