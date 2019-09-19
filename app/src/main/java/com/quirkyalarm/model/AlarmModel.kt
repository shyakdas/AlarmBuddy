package com.quirkyalarm.model

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Entity
import android.arch.persistence.room.PrimaryKey
import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Entity(tableName = "quirky_alarm")
@Parcelize
data class AlarmModel(

    @PrimaryKey
    @ColumnInfo(name = "alarm_id")
    var alarm_id: Long,

    @ColumnInfo(name = "alarm_time")
    var mAlarmTime: String,

    @ColumnInfo(name = "alarm_repeat")
    var mAlarmRepeatDays: String,

    @ColumnInfo(name = "alarm_name")
    var mAlarmLabel: String,

    @ColumnInfo(name = "alarm_status")
    var mAlarmStatus: Boolean,

    @ColumnInfo(name = "snooze")
    var snoozeModel: String,

    @ColumnInfo(name = "activated_theme")
    var themeModel: String,

    @ColumnInfo(name = "difficulty_level")
    var difficultyModel: String

) : Parcelable