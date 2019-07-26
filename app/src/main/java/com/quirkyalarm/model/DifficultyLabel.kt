package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class DifficultyLabel(var themeId: Int, var label: String) : Parcelable