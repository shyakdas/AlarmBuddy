package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Repeat(var days: String, var isSelected: Boolean) : Parcelable