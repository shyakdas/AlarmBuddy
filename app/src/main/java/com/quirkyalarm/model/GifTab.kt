package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class GifTab(var themeId: Int, var themeResourceID: Int?, var themeName: String, var isActiveTheme: Boolean) :
    Parcelable