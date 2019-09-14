package com.quirkyalarm.model

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Entity
import android.arch.persistence.room.PrimaryKey
import android.os.Parcelable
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
    var isActiveTheme: Boolean
) :
    Parcelable