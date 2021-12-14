package com.quirkyalarm.screens.alarmsettings.alarmutils

import android.app.TimePickerDialog
import android.content.Context
import android.content.DialogInterface
import android.widget.Button
import androidx.core.content.ContextCompat
import com.quirkyalarm.R
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.widget.QAImageView
import com.quirkyalarm.widget.imageutil.QAImageUtil

class AlarmViewUtils {

    companion object {

        fun setClockView(timePickerDialog: TimePickerDialog, context: Context) {
            val mNegativeButton: Button =
                timePickerDialog.getButton(DialogInterface.BUTTON_NEGATIVE)
            mNegativeButton.setTextColor(ContextCompat.getColor(context, R.color.grey))
            val mPositiveButton: Button =
                timePickerDialog.getButton(DialogInterface.BUTTON_POSITIVE)
            mPositiveButton.setTextColor(ContextCompat.getColor(context, R.color.colorAccent))
            mPositiveButton.typeface = context.resources.getFont(R.font.proza_libre_semi_bold)
            mNegativeButton.typeface = context.resources.getFont(R.font.proza_libre_semi_bold)
        }

        fun setActivatedThemeImage(activateThemeId: Int, context: Context, view: QAImageView) {
            when (activateThemeId) {
                QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY -> setActivatedThemeGif(
                    R.drawable.cat01,
                    context,
                    view
                )
                QuirkyAlarmConstant.HAMSTER_THEME_KEY -> setActivatedThemeGif(
                    R.drawable.hamster01,
                    context,
                    view
                )
                QuirkyAlarmConstant.PENGU_THEME_KEY -> setActivatedThemeGif(
                    R.drawable.pengu01,
                    context,
                    view
                )
                else -> setActivatedThemeGif(R.drawable.cat01, context, view)
            }
        }

        private fun setActivatedThemeGif(theme: Int, context: Context, view: QAImageView) {
            QAImageUtil.loadGif(view, theme, null)
        }
    }
}