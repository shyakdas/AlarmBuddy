package com.quirkyalarm.utils

import android.arch.persistence.room.TypeConverter
import com.google.gson.Gson
import com.quirkyalarm.model.ThemeItemModel

class ThemeItemConverter {

    @TypeConverter
    fun listToJson(value: List<ThemeItemModel>?): String {

        return Gson().toJson(value)
    }

    @TypeConverter
    fun jsonToList(value: String): List<ThemeItemModel>? {

        val objects =
            Gson().fromJson(value, Array<ThemeItemModel>::class.java) as Array<ThemeItemModel>
        return objects.toList()
    }
}