package com.quirkyalarm.database

import androidx.room.*
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.RepeatEntity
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
     * Updating the alarm snooze status in the data base
     *
     * @param alarmId the unique id of the alarm
     * @param snoozeStatus the snooze state. {@code true} means snooze ON and {code 1} means OFF
     */
    @Query("UPDATE quirky_alarm SET isSnoozeOn =:snoozeStatus WHERE alarmID= :alarmId")
    fun updateSnoozeState(alarmId: Int, snoozeStatus: Boolean)

    /**
     * Get the days in which the alarm is to be repeated.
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
     * @param entity The [AlarmModel] object that is to be inserted.
     */
    @Insert(entity = AlarmModel::class, onConflict = OnConflictStrategy.REPLACE)
    fun addAlarm(entity: AlarmModel)

    /**
     * Get the unique id of an alarm.
     *
     * @param hour The alarm hour.
     * @param mins The alarm mins.
     * @return The unique alarm ID.
     */
    @Query("SELECT alarmID FROM quirky_alarm WHERE alarmHour = :hour AND alarmMinutes = :mins")
    fun getAlarmId(hour: Int, mins: Int): Int

    /**
     * Executes a query to delete an alarm. The specific alarm is determined by the supplied arguments.
     *
     * @param hour The hour of the alarm.
     * @param mins The minute of the alarm.
     */
    @Query("DELETE FROM quirky_alarm WHERE alarmHour = :hour AND alarmMinutes = :mins")
    fun deleteAlarm(hour: Int, mins: Int)

    /**
     * Retrieves the alarm list from the database, ordered by the alarm hour and minutes.
     * @return A list of [AlarmModel] type containing objects of the aforesaid class representing
     * alarms.
     */
    @Query("SELECT * FROM quirky_alarm ORDER BY alarmHour, alarmMinutes")
    fun getAlarms(): List<AlarmModel>?

    /**
     * Update an alarm date.
     * @param hour          The alarm hour.
     * @param mins          The alarm mins.
     * @param newDayOfMonth The NEW day of month.
     * @param newMonth      The NEW Month.
     * @param newYear       The NEW Year.
     */
    @Query("UPDATE quirky_alarm SET alarmDay = :newDayOfMonth, alarmMonth = :newMonth, alarmYear = :newYear WHERE " + "alarmHour = :hour AND alarmMinutes = :mins")
    fun updateAlarmDate(hour: Int, mins: Int, newDayOfMonth: Int, newMonth: Int, newYear: Int)

    /**
     * Changes the `hasUserChosenDate` variable in the database.
     * @param alarmId  The alarm ID.
     * @param newState The new state. Pass 0 if `false` and 1 if `true`.
     */
    @Query("UPDATE quirky_alarm SET hasUserChosenDate = :newState WHERE alarmID = :alarmId")
    fun toggleHasUserChosenDate(alarmId: Int, newState: Int)

    /**
     * Inserts the repeat days into [RepeatEntity].
     * @param repeatEntity The object to be inserted.
     */
    @Insert(entity = RepeatEntity::class, onConflict = OnConflictStrategy.REPLACE)
    fun insertRepeatData(repeatEntity: RepeatEntity)

    /**
     * Returns the alarm details.
     *
     * @param hour The hour of the alarm.
     * @param mins The minute of the alarm.
     * @return An [AlarmEntity] object containing the details of the alarm.
     */
    @Query("SELECT * FROM quirky_alarm WHERE alarmHour = :hour AND alarmMinutes = :mins")
    fun getAlarmDetails(hour: Int, mins: Int): List<AlarmModel>

    /**
     * Get the number of alarms in the database.
     * @return Number of alarms in the database.
     */
    @Query("SELECT COUNT(*) FROM quirky_alarm")
    fun getNumberOfAlarms(): Int?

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