package com.quirkyalarm.utils;

import android.content.res.Resources;
import android.util.DisplayMetrics;

import com.quirkyalarm.QuirkyAlarm;

/**
 * Created by ishwarverma on 28/09/16.
 */
public class DimensUtils {
    public static int getDimensionInPixel(int resId) {
        return QuirkyAlarm.Companion.applicationContext().getResources().getDimensionPixelSize(resId);
    }

    public static float getDimensionInFloat(int resId) {
        return QuirkyAlarm.Companion.applicationContext().getResources().getDimension(resId);
    }

    public static int convertDpToPixel(int dps) {
        final float scale = QuirkyAlarm.Companion.applicationContext().getResources().getDisplayMetrics().density;
        int pixels = (int) (dps * scale + 0.5f);
        return pixels;
    }

    public static int convertDpToPixel(float dps) {
        final float scale = QuirkyAlarm.Companion.applicationContext().getResources().getDisplayMetrics().density;
        int pixels = (int) (dps * scale + 0.5f);
        return pixels;
    }

    public static int convertPixelsToDp(int px) {
        Resources resources = QuirkyAlarm.Companion.applicationContext().getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        int dp = (int) (px / metrics.density);
        return dp;
    }

    public static int getDeviceWidth() {
        Resources resources =  QuirkyAlarm.Companion.applicationContext().getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        return metrics.widthPixels;
    }

    public static int getDeviceHeight() {
        Resources resources =  QuirkyAlarm.Companion.applicationContext().getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        return metrics.heightPixels;
    }
}
