package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class DifficultyModel(
    var difficultyLabel: String,
    var isSelected: Boolean
) : Parcelable