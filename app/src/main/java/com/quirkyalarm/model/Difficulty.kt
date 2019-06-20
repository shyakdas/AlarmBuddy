package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Difficulty(var difficultyLabel: String, var isSelected: Boolean) : Parcelable