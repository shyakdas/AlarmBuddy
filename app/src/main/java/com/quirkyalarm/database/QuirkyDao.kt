package com.quirkyalarm.database

import android.arch.persistence.room.*
import com.quirkyalarm.model.AlarmItem
import io.reactivex.Flowable

@Dao
interface QuirkyDao {

    @Query("SELECT * FROM quirky_alarm")
    fun getAlarmList(): Flowable<List<AlarmItem>>

    @Insert
    fun insertAlarm(vararg alarmItem: AlarmItem)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    fun updateAlarm(item: AlarmItem)
}