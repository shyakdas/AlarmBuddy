package com.quirkyalarm.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.quirkyalarm.data.model.AlarmModel
import com.quirkyalarm.data.model.DifficultyModel
import com.quirkyalarm.data.model.RepeatEntity
import com.quirkyalarm.data.model.ThemeModel
import com.quirkyalarm.utils.ConverterUtils

@Database(
    entities = [(AlarmModel::class), (ThemeModel::class), (DifficultyModel::class), (RepeatEntity::class)],
    version = 2,
    exportSchema = false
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
                    ).fallbackToDestructiveMigration().build()
                }
            }
            return INSTANCE
        }
    }
}