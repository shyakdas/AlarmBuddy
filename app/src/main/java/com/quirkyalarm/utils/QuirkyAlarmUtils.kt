package com.quirkyalarm.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Context.AUDIO_SERVICE
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.view.View
import com.quirkyalarm.R
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.USER_RATED
import java.text.NumberFormat
import java.time.Duration

class QuirkyAlarmUtils {

    companion object {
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

        fun onVibration(activity: Context) {

        }

        fun getVersionCode(activity: Activity): Int {
            try {
                return activity.packageManager.getPackageInfo(activity.packageName, 0).versionCode
            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
            }
            return -1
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

        fun setAlphaValueForRepeat(
            isExpandable: Boolean,
            alarmTimeView: View,
            animationLayout: View,
            difficultyLayout: View,
            labelLayout: View,
            snoozeLayout: View,
            volumeLayout: View,
            view: View
        ) {
            if (isExpandable) {
                alarmTimeView.alpha = 0.3f
                animationLayout.alpha = 0.3f
                difficultyLayout.alpha = 0.3f
                labelLayout.alpha = 0.3f
                snoozeLayout.alpha = 0.3f
                volumeLayout.alpha = 0.3f
                view.visibility = View.GONE
            } else {
                alarmTimeView.alpha = 0.99f
                animationLayout.alpha = 0.99f
                difficultyLayout.alpha = 0.99f
                labelLayout.alpha = 0.99f
                snoozeLayout.alpha = 0.99f
                volumeLayout.alpha = 0.99f
                view.visibility = View.VISIBLE
            }
        }

        fun setAlphaValueForSnooze(
            isExpandable: Boolean,
            alarmTimeView: View,
            animationLayout: View,
            difficultyLayout: View,
            labelLayout: View,
            repeatLayout: View,
            volumeLayout: View,
            view: View
        ) {
            if (isExpandable) {
                alarmTimeView.alpha = 0.3f
                animationLayout.alpha = 0.3f
                difficultyLayout.alpha = 0.3f
                labelLayout.alpha = 0.3f
                repeatLayout.alpha = 0.3f
                volumeLayout.alpha = 0.3f
                view.visibility = View.GONE
            } else {
                alarmTimeView.alpha = 0.99f
                animationLayout.alpha = 0.99f
                difficultyLayout.alpha = 0.99f
                labelLayout.alpha = 0.99f
                repeatLayout.alpha = 0.99f
                volumeLayout.alpha = 0.99f
                view.visibility = View.VISIBLE
            }
        }

        fun setAlphaValueForVolume(
            isExpandable: Boolean,
            alarmTimeView: View,
            animationLayout: View,
            difficultyLayout: View,
            labelLayout: View,
            repeatLayout: View,
            snoozeLayout: View,
            view: View
        ) {
            if (isExpandable) {
                alarmTimeView.alpha = 0.3f
                animationLayout.alpha = 0.3f
                difficultyLayout.alpha = 0.3f
                labelLayout.alpha = 0.3f
                repeatLayout.alpha = 0.3f
                snoozeLayout.alpha = 0.3f
                view.visibility = View.GONE
            } else {
                alarmTimeView.alpha = 0.99f
                animationLayout.alpha = 0.99f
                difficultyLayout.alpha = 0.99f
                labelLayout.alpha = 0.99f
                repeatLayout.alpha = 0.99f
                snoozeLayout.alpha = 0.99f
                view.visibility = View.VISIBLE
            }
        }

        fun initMusicForVolume(isVolumeInit: Boolean, activateThemeId: Int, context: Context) {
            if (!isVolumeInit) {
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
        }

        fun getSystemCurrentVolume(context: Context): Int {
            val mAudioManager = context.getSystemService(AUDIO_SERVICE) as AudioManager
            val currentVolume: Int = mAudioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val maxVolume: Int = mAudioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            return 100 * currentVolume/maxVolume;
        }
    }
}