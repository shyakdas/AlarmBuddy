package com.quirkyalarm.utils

import android.arch.persistence.room.TypeConverter
import com.google.gson.Gson
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.ThemeItemModel

class ConverterUtils {

    @TypeConverter
    fun themeItemListToJson(value: List<ThemeItemModel>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun jsonToThemeItemList(value: String): List<ThemeItemModel>? {

        val objects =
            Gson().fromJson(value, Array<ThemeItemModel>::class.java) as Array<ThemeItemModel>
        return objects.toList()
    }

    @TypeConverter
    fun repeatItemListToJson(value: List<RepeatModel>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun jsonToRepeatItemList(value: String): List<RepeatModel>? {
        val objects =
            Gson().fromJson(value, Array<RepeatModel>::class.java) as Array<RepeatModel>
        return objects.toList()
    }
}