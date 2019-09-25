package com.quirkyalarm.model

import android.arch.persistence.room.TypeConverters
import android.os.Parcelable
import com.quirkyalarm.utils.ConverterUtils
import kotlinx.android.parcel.Parcelize

@TypeConverters(ConverterUtils::class)
@Parcelize
data class ThemeItemModel(var themeResourceID: Int) : Parcelable