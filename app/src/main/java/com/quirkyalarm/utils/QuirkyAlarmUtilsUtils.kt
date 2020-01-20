package com.quirkyalarm.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.quirkyalarm.R
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.USER_RATED


class QuirkyAlarmUtilsUtils {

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

        fun snackBar(context: Context?, message: String, rootView: View) {
            val snackBar = Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT)
            snackBar.view.setBackgroundColor(ContextCompat.getColor(context!!, R.color.colorAccent))
            snackBar.show()
        }

        fun onVibration(activity: Context) {
            val vibrator: Vibrator = activity.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        QuirkyAlarmConstant.VIBRATION_TIME,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                vibrator.vibrate(QuirkyAlarmConstant.VIBRATION_TIME)
            }
        }

        fun getVersionCode(activity: Activity): Int {
            try {
                return activity.packageManager.getPackageInfo(activity.packageName, 0).versionCode
            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
            }
            return -1
        }
    }
}