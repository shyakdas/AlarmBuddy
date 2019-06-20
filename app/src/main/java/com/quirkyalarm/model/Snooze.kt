package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Snooze(var snoozeTime: String?, var isSelected: Boolean) : Parcelable