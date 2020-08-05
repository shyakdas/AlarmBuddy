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

    @Query("SELECT * FROM quirky_alarm WHERE alarm_status=:alarmStatus")
    fun getActivatedAlarm(alarmStatus: Boolean):Flowable<List<AlarmModel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAlarm(vararg alarmItem: AlarmModel)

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