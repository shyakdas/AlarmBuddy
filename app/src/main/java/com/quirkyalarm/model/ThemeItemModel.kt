package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ThemeItemModel(var themeId: Int, var themeResourceID: Int) : Parcelable