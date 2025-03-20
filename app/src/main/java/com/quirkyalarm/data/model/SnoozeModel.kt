package com.quirkyalarm.data.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class SnoozeModel(var snoozeTime: Int, var isSelected: Boolean) : Parcelable