package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class GifTheme(var themeId: Int, var themeResourceID: Int?) : Parcelable