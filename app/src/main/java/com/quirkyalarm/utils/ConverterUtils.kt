package com.quirkyalarm.utils

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.quirkyalarm.data.model.ThemeItemModel

/**
 * This class is using to covert all strings to Gson,
 * TODO may be we need to remove this later
 */
class ConverterUtils {

    /**
     * This method will return string
     * @param value, passing the list of values of ThemeModel
     */
    @TypeConverter
    fun themeItemListToJson(value: List<ThemeItemModel>?): String {
        return Gson().toJson(value)
    }

    /**
     * This method will return list of ThemeModel
     * @param value pass the string
     */
    @TypeConverter
    fun jsonToThemeItemList(value: String): List<ThemeItemModel> {

        val objects =
            Gson().fromJson(value, Array<ThemeItemModel>::class.java) as Array<ThemeItemModel>
        return objects.toList()
    }
}