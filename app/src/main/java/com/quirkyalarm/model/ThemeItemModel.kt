package com.quirkyalarm.model

import android.arch.persistence.room.TypeConverters
import android.os.Parcelable
import com.quirkyalarm.utils.ThemeItemConverter
import kotlinx.android.parcel.Parcelize

@TypeConverters(ThemeItemConverter::class)
@Parcelize
data class ThemeItemModel(var themeResourceID: Int) : Parcelable