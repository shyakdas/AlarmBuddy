package com.quirkyalarm.database

import androidx.room.*
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import io.reactivex.Flowable
import io.reactivex.Single

@Dao
interface QuirkyDao {

    // Below DAO is for Alarm List

    @Query("SELECT * FROM quirky_alarm")
    fun getAlarmList(): Flowable<List<AlarmModel>>

    @Insert
    fun insertAlarm(vararg alarmItem: AlarmModel)

    @Query("UPDATE quirky_alarm SET alarm_time_millis=:alarmTimeMillis, alarm_time=:alarmTime,alarm_repeat=:alarmRepeatDays,alarm_label=:alarmLevel,alarm_status=:alarmStatus,snooze=:snoozeTime,activated_theme=:themeId,difficulty_level=:difficultyId WHERE alarmId=:id")
    fun updateAlarm(
        id: Long,
        alarmTimeMillis: Long,
        alarmTime: String,
        alarmRepeatDays: String,
        alarmLevel: String,
        alarmStatus: Boolean,
        snoozeTime: Int,
        themeId: Int,
        difficultyId: Int
    )

    @Query("UPDATE quirky_alarm SET alarm_status=:alarmStatus WHERE alarm_time_millis = :alarmId")
    fun updateAlarmStatus(alarmStatus: Boolean, alarmId: Long)

    @Delete
    fun deleteAlarm(item: AlarmModel)

    // Below DAO is for Theme

    @Query("SELECT * FROM theme")
    fun getThemeList(): Flowable<List<ThemeModel>>

    @Query("SELECT * FROM theme WHERE theme_id=:themeId")
    fun getThemeItem(themeId: Int): Single<ThemeModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTheme(alarmItem: ArrayList<ThemeModel>)

    @Query("SELECT * FROM theme WHERE theme_id=:themeId")
    fun getThemeById(themeId: Int): ThemeModel

    // Below Dao is for Difficulty level

    @Query("SELECT * FROM difficulty_level")
    fun getDifficultyList(): Flowable<List<DifficultyModel>>

    @Query("SELECT * FROM difficulty_level WHERE difficulty_id=:difficultyId")
    fun getDifficultyItem(difficultyId: Int): Single<DifficultyModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertDifficultyLevel(difficultyModel: ArrayList<DifficultyModel>)

    @Query("SELECT * FROM difficulty_level WHERE difficulty_id=:difficultyId")
    fun getDifficultyLabelById(difficultyId: Int): DifficultyModel
}