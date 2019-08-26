package com.quirkyalarm.database

import android.arch.persistence.room.Database
import android.arch.persistence.room.Room
import android.arch.persistence.room.RoomDatabase
import android.content.Context
import com.quirkyalarm.model.AlarmItem

@Database(entities = [(AlarmItem::class)], version = 1)
abstract class QuirkyAlarmDatabase : RoomDatabase() {

    abstract fun alarmListDao(): QuirkyDao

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