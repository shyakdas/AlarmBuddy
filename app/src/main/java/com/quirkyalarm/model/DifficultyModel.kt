package com.quirkyalarm.model

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Entity
import android.arch.persistence.room.PrimaryKey
import android.arch.persistence.room.TypeConverters
import android.os.Parcelable
import com.quirkyalarm.utils.ThemeItemConverter
import kotlinx.android.parcel.Parcelize

@Entity(tableName = "difficulty_level")
@Parcelize
data class DifficultyModel(

    @ColumnInfo(name = "theme_id")
    @PrimaryKey
    var themeId: Int,

    @ColumnInfo(name = "difficulty_label")
    var label: String,

    @ColumnInfo(name = "is_active")
    var isActive: Boolean,

    @TypeConverters(ThemeItemConverter::class)
    @ColumnInfo(name = "theme_option_list")
    var mList: String
) : Parcelable