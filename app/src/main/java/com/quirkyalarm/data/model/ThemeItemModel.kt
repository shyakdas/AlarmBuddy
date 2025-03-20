package com.quirkyalarm.data.model

import android.os.Parcelable
import androidx.room.TypeConverters
import com.quirkyalarm.utils.ConverterUtils
import kotlinx.android.parcel.Parcelize

@TypeConverters(ConverterUtils::class)
@Parcelize
data class ThemeItemModel(var themeResourceID: Int, var isActiveTheme: Boolean) : Parcelable