package com.quirkyalarm.screens.alarmsettings.alarmutils

import android.app.TimePickerDialog
import android.content.Context
import android.content.DialogInterface
import android.os.Build
import android.widget.Button
import androidx.core.content.ContextCompat
import com.quirkyalarm.R

class AlarmViewUtils {

    companion object {

        private fun setClockView(timePickerDialog: TimePickerDialog, context: Context) {
            val mNegativeButton: Button =
                timePickerDialog.getButton(DialogInterface.BUTTON_NEGATIVE)
            mNegativeButton.setTextColor(ContextCompat.getColor(context, R.color.grey))
            val mPositiveButton: Button =
                timePickerDialog.getButton(DialogInterface.BUTTON_POSITIVE)
            mPositiveButton.setTextColor(ContextCompat.getColor(context, R.color.colorAccent))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mPositiveButton.typeface = context.resources.getFont(R.font.proza_libre_semi_bold)
                mNegativeButton.typeface = context.resources.getFont(R.font.proza_libre_semi_bold)
            }
        }
    }
}