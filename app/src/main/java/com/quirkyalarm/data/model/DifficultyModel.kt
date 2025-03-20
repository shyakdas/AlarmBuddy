package com.quirkyalarm.data.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.quirkyalarm.utils.ConverterUtils
import kotlinx.android.parcel.Parcelize

@Entity(tableName = "difficulty_level")
@Parcelize
data class DifficultyModel(

    @ColumnInfo(name = "difficulty_id")
    @PrimaryKey
    var difficultyId: Int,

    @ColumnInfo(name = "difficulty_label")
    var label: String,

    @ColumnInfo(name = "is_active")
    var isActive: Boolean,

    @TypeConverters(ConverterUtils::class)
    @ColumnInfo(name = "theme_option_list")
    var mList: String
) : Parcelable