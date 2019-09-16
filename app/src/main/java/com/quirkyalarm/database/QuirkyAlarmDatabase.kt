package com.quirkyalarm.database

import android.arch.persistence.room.Database
import android.arch.persistence.room.Room
import android.arch.persistence.room.RoomDatabase
import android.content.Context
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel

@Database(
    entities = [(AlarmModel::class), (ThemeModel::class), (DifficultyModel::class)],
    version = 1
)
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