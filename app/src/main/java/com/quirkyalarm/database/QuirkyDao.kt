package com.quirkyalarm.database

import android.arch.persistence.room.*
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.ThemeModel
import io.reactivex.Flowable

@Dao
interface QuirkyDao {

    @Query("SELECT * FROM quirky_alarm")
    fun getAlarmList(): Flowable<List<AlarmModel>>

    @Insert
    fun insertAlarm(vararg alarmItem: AlarmModel)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    fun updateAlarm(item: AlarmModel)

    @Query("SELECT * FROM theme")
    fun getThemeList(): Flowable<List<ThemeModel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTheme(vararg alarmItem: ThemeModel)

    @Query("UPDATE theme SET is_active=:isActive WHERE theme_id=:themeId")
    fun updateTheme(isActive: Boolean, themeId: Int)
}