package com.quirkyalarm.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class AlarmItemModel(
    var mAlarmTime: String,
    var mAlarmRepeatDays: String,
    var mAlarmLabel: String,
    var mAlarmStatus: Boolean
) : Parcelable