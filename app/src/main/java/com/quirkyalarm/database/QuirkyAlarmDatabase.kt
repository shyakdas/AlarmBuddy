package com.quirkyalarm.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.ConverterUtils

@Database(
    entities = [(AlarmModel::class), (ThemeModel::class), (DifficultyModel::class)],
    version = 1
)
@TypeConverters(ConverterUtils::class)
abstract class QuirkyAlarmDatabase : RoomDatabase() {

    abstract fun quirkyDao(): QuirkyDao

    companion object {
        var INSTANCE: QuirkyAlarmDatabase? = null

        fun getAppDatabase(context: Context): QuirkyAlarmDatabase? {
            if (INSTANCE == null) {
                synchronized(QuirkyAlarmDatabase::class) {
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        QuirkyAlarmDatabase::class.java,
                        "quirky_database"
                    ).build()
                }
            }
            return INSTANCE
        }

        fun destroyDatabase() {
            INSTANCE = null
        }
    }
}