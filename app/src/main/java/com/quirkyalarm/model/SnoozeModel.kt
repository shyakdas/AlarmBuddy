package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class SnoozeModel(var snoozeTime: String?, var isSelected: Boolean) : Parcelable