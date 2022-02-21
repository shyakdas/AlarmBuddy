package com.quirkyalarm.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Context.AUDIO_SERVICE
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.util.Log
import androidx.appcompat.app.AlertDialog
import com.quirkyalarm.R
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.USER_RATED
import java.text.NumberFormat
import java.time.Duration

/**
 * This class will hold all the common methods which are using in different place
 * All the method are static over here
 */
class QuirkyAlarmUtils {

    companion object {
        /**
         * This function will help the user to navigate to play Store
         * @param context, Is needed to call the navigation methods
         */
        fun navigateToPlayStore(context: Context) {
            val appPackageName: String =
                context.packageName // getPackageName() from Context or Activity object

            try {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=$appPackageName")
                    )
                )
            } catch (exception: ActivityNotFoundException) {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=$appPackageName")
                    )
                )
            }
        }

        /**
         * This function is used to handle the data if user have rated the application in play store
         * by In app review
         */
        fun isUserRated(context: Context): Boolean {
            var isUserRate: Boolean
            val sharedPreferenceUtils = SharedPreferenceUtils.getInstance(context)
            sharedPreferenceUtils.apply {
                isUserRate = this?.getBoolanValue(USER_RATED, false) ?: false
            }
            return isUserRate
        }

        fun setUserRated(context: Context, isToRate: Boolean) {
            val sharedPreferenceUtils = SharedPreferenceUtils.getInstance(context)
            sharedPreferenceUtils.run { this?.setValue(USER_RATED, isToRate) }
        }

        /**
         * Converts a [Duration] object to human-readable form.
         * @return The duration in a human-readable form.
         */
        fun getDuration(duration: Duration, context: Context): String {
            var totalDuration = duration
            val numFormat = NumberFormat.getInstance()
            numFormat.isGroupingUsed = false
            val days = totalDuration.toDays()
            totalDuration = totalDuration.minusDays(days)
            val hours = duration.toHours()
            totalDuration = totalDuration.minusHours(hours)
            val minutes = totalDuration.toMinutes()
            val msg: String = if (days == 0L) {
                if (hours == 0L) {
                    numFormat.format(minutes) + context.resources.getQuantityString(
                        R.plurals.mins,
                        minutes.toInt()
                    )
                } else {
                    (numFormat.format(hours) + context.resources.getQuantityString(
                        R.plurals.hour,
                        hours.toInt()
                    )
                            + context.getString(R.string.and)
                            + numFormat.format(minutes) + context.resources.getQuantityString(
                        R.plurals.mins,
                        minutes.toInt()
                    ))
                }
            } else {
                (numFormat.format(days) + context.resources.getQuantityString(
                    R.plurals.day,
                    days.toInt()
                ) + ", "
                        + numFormat.format(hours) + context.resources.getQuantityString(
                    R.plurals.hour,
                    hours.toInt()
                )
                        + context.getString(R.string.and)
                        + numFormat.format(minutes) + " " + context.resources.getQuantityString(
                    R.plurals.mins,
                    minutes.toInt()
                ))
            }
            return msg
        }

        fun initMusicForVolume(activateThemeId: Int, context: Context) {
            when (activateThemeId) {
                QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY -> {
                    QuirkyAlarmExoPlayer.initializePlayer(context, R.raw.kittyparty)
                }
                QuirkyAlarmConstant.HAMSTER_THEME_KEY -> {
                    QuirkyAlarmExoPlayer.initializePlayer(context, R.raw.hamster)
                }
                QuirkyAlarmConstant.PENGU_THEME_KEY -> {
                    QuirkyAlarmExoPlayer.initializePlayer(context, R.raw.penguine)
                }
            }
        }

        /**
         * To get the current volume of the system
         */
        fun getSystemCurrentVolume(context: Context): Int {
            val mAudioManager = context.getSystemService(AUDIO_SERVICE) as AudioManager
            val currentVolume: Int = mAudioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val maxVolume: Int = mAudioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            return 100 * currentVolume / maxVolume
        }

        /**
         * This function will decide whether user have to forcefully update the app or not
         */
        fun checkMandateVersionApplicable(minVersion: String, appVersion: String): Boolean {
            return try {
                val minVersionInt = minVersion.toInt()
                val appVersionInt = appVersion.toInt()
                minVersionInt > appVersionInt
            } catch (exp: NumberFormatException) {
                false
            }
        }

        /**
         * This function will return the app version
         */
        fun getAppVersion(context: Context): String {
            var result: String? = ""
            try {
                result = context.packageManager
                    .getPackageInfo(context.packageName, 0).versionName
            } catch (e: PackageManager.NameNotFoundException) {
                Log.e("TAG", e.message!!)
            }
            return result ?: ""
        }

        /**
         * This function will return the digit of the app version with any alpha numeric
         */
        fun getAppVersionWithoutAlphaNumeric(result: String): String {
            return result.replace(".", "")
        }

        /**
         * On force update needed, user will see a alert dialog
         */
        fun onUpdateNeeded(context: Context) {
            val dialogBuilder = AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.update_app))
                .setCancelable(false)
                .setMessage(context.getString(R.string.dialog_update_available_message))
                .setPositiveButton(context.getString(R.string.update_now))
                { _, _ ->
                    navigateToPlayStore(context)
                }
            val dialog: AlertDialog = dialogBuilder.create()
            dialog.show()
        }
    }
}