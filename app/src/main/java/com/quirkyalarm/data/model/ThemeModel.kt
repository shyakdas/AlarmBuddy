package com.quirkyalarm.data.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.quirkyalarm.utils.ConverterUtils
import kotlinx.android.parcel.Parcelize

@Entity(tableName = "theme")
@Parcelize
data class ThemeModel(
    @ColumnInfo(name = "theme_id")
    @PrimaryKey
    var themeId: Int,

    @ColumnInfo(name = "theme_resource_id")
    var themeResourceID: Int?,

    @ColumnInfo(name = "theme_name")
    var themeName: String,

    @ColumnInfo(name = "is_active")
    var isActiveTheme: Boolean,

    @TypeConverters(ConverterUtils::class)
    @ColumnInfo(name = "theme_option_list")
    var mList: String
) : Parcelable