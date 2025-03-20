package com.quirkyalarm.data.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class RepeatModel(var days: String, var isSelected: Boolean) : Parcelable