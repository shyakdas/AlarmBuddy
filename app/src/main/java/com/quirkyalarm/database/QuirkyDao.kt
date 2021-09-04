package com.quirkyalarm.database

import androidx.room.*
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel

@Dao
interface QuirkyDao {

    @Query("SELECT * FROM quirky_alarm")
    fun getAlarmList(): List<AlarmModel>

    @Query("SELECT * FROM quirky_alarm  WHERE alarmID=:alarmId")
    fun getAlarmModel(alarmId: Int): AlarmModel

    /**
     * Toggles the alarm state in the database.
     *
     * @param alarmId       The unique id of the alarm.
     * @param newAlarmState The new alarm state. {@code 0} means OFF and {code 1} means ON.
     */
    @Query("UPDATE quirky_alarm SET isAlarmOn = :newAlarmState WHERE alarmID = :alarmId")
    fun toggleAlarm(alarmId: Int, newAlarmState: Int)

    /**
     * Get the days in which the alarm is to be repeated.
     *
     * @param alarmId The unique ID of the alarm.
     * @return The days in which the alarm is to be repeated. If repeat is off, this may return null.
     */
    @Query("SELECT repeatDay from alarm_repeat_entity WHERE alarmID = :alarmId")
    fun getAlarmRepeatDays(alarmId: Int): List<Int>?

    @Query("UPDATE quirky_alarm SET alarmCount = :alarmCount WHERE alarmID = :alarmId")
    fun updateCountAlarm(alarmId: Int, alarmCount: Int)

    /**
     * Get only the alarms that are currently active, i.e., in ON state.
     *
     * @return The alarms that are currently active, i.e., in ON state.
     */
    @Query("SELECT * FROM quirky_alarm WHERE isAlarmOn = 1 ORDER BY alarmHour, alarmMinutes")
    fun getActiveAlarms(): List<AlarmModel>

    /**
     * Inserts an alarm into the database. On conflict, the old alarm is replaced by the new alarm.
     *
     * @param alarmEntity The [AlarmModel] object that is to be inserted.
     */
    @Insert(entity = AlarmModel::class, onConflict = OnConflictStrategy.REPLACE)
    fun addAlarm(alarmEntity: AlarmModel)

    /**
     * Get the unique id of an alarm.
     *
     * @param hour The alarm hour.
     * @param mins The alarm mins.
     * @return The unique alarm ID.
     */
    @Query("SELECT alarmID FROM quirky_alarm WHERE alarmHour = :hour AND alarmMinutes = :mins")
    fun getAlarmId(hour: Int, mins: Int): Int


    ///// This are the old alarm model --  /////model

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAlarm(vararg alarmItem: AlarmModel)

    @Delete
    fun deleteAlarm(item: AlarmModel)

    @Query("SELECT * FROM theme")
    fun getThemeList(): List<ThemeModel>

    @Query("SELECT * FROM theme WHERE theme_id=:themeId")
    suspend fun getThemeItem(themeId: Int): List<ThemeModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTheme(alarmItem: ArrayList<ThemeModel>)

    @Query("SELECT * FROM theme WHERE theme_id=:themeId")
    fun getThemeById(themeId: Int): ThemeModel

    @Query("SELECT * FROM difficulty_level")
    fun getDifficultyList(): List<DifficultyModel>

    @Query("SELECT * FROM difficulty_level WHERE difficulty_id=:difficultyId")
    fun getDifficultyItem(difficultyId: Int): List<DifficultyModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertDifficultyLevel(difficultyModel: ArrayList<DifficultyModel>)

    @Query("SELECT * FROM difficulty_level WHERE difficulty_id=:difficultyId")
    fun getDifficultyLabelById(difficultyId: Int): DifficultyModel
}