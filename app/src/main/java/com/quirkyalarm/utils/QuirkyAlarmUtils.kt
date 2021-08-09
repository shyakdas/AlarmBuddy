package com.quirkyalarm.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.USER_RATED


class QuirkyAlarmUtils {

    companion object {
        fun getInstance(): QuirkyAlarmUtils {
            return QuirkyAlarmUtils()
        }
    }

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
}