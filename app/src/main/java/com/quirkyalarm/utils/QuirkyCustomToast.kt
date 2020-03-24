package com.quirkyalarm.utils

import android.app.Activity
import android.graphics.Color
import android.view.LayoutInflater
import android.widget.Toast
import com.quirkyalarm.QuirkyAlarmApplication
import com.quirkyalarm.R
import kotlinx.android.synthetic.main.custom_toast_layout.view.*

class QuirkyCustomToast {
    companion object {
        const val GRAVITY_BOTTOM = 80
        private lateinit var layoutInflater: LayoutInflater
        val toast = Toast(QuirkyAlarmApplication.applicationContext())

        fun infoToast(context: Activity, message: String) {
            layoutInflater = LayoutInflater.from(context)
            val layout = layoutInflater.inflate(
                R.layout.custom_toast_layout,
                (context).findViewById(R.id.custom_toast_layout)
            )
            layout.custom_toast_message.setTextColor(Color.WHITE)
            layout.custom_toast_message.text = message
            toast.duration = Toast.LENGTH_SHORT
            toast.setGravity(GRAVITY_BOTTOM, 0, 20)
            toast.view = layout
            toast.show()
        }


        fun cancelAllToast() {
            toast.cancel()
        }
    }
}