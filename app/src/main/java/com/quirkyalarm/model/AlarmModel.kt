package com.quirkyalarm.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.quirkyalarm.utils.ConverterUtils
import kotlinx.android.parcel.Parcelize

@Entity(tableName = "quirky_alarm")
@Parcelize
data class AlarmModel(

    @PrimaryKey
    @ColumnInfo(name = "alarm_id")
    var alarm_id: Long,

    @ColumnInfo(name = "alarm_time")
    var mAlarmTime: String,

    @TypeConverters(ConverterUtils::class)
    @ColumnInfo(name = "alarm_repeat")
    var mAlarmRepeatDays: String,

    @ColumnInfo(name = "alarm_label")
    var mAlarmLabel: String,

    @ColumnInfo(name = "alarm_status")
    var mAlarmStatus: Boolean,

    @ColumnInfo(name = "snooze")
    var snoozeModel: String,

    @ColumnInfo(name = "activated_theme")
    var themeId: Int,

    @ColumnInfo(name = "difficulty_level")
    var difficultyId: Int

) : Parcelable