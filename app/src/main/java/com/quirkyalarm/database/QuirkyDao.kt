package com.quirkyalarm.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.RepeatEntity
import com.quirkyalarm.model.ThemeModel

/**
 * Data Access Object (DAO) interface for AlarmBuddy application.
 * This interface defines methods for interacting with the underlying data storage, typically a database,
 * in the AlarmBuddy application. DAOs provide convenient methods to perform CRUD (Create, Read, Update, Delete)
 * operations on the data entities.
 */
@Dao
interface QuirkyDao {

    /**
     * Retrieves a list of AlarmModel objects from the data storage.
     * This function queries the data storage to retrieve a list of AlarmModel objects representing alarms in the application.
     * @return A List of AlarmModel objects representing alarms.
     */
    @Query("SELECT * FROM quirky_alarm")
    fun getAlarmList(): List<AlarmModel>

    /**
     * Retrieves a specific AlarmModel object from the data storage based on the provided alarm ID.
     * This function queries the data storage to retrieve a specific AlarmModel object identified by the given alarm ID.
     * @param alarmId The ID of the alarm to retrieve.
     * @return The AlarmModel object representing the requested alarm.
     */
    @Query("SELECT * FROM quirky_alarm  WHERE alarmID=:alarmId")
    fun getAlarmModel(alarmId: Int): AlarmModel

    /**
     * Toggles the alarm state for a specific alarm in the data storage.
     * This function updates the alarm state of a specific alarm identified by the given alarm ID in the data storage.
     * @param alarmId The ID of the alarm to toggle.
     * @param newAlarmState The new alarm state to set (0 for off, 1 for on).
     */
    @Query("UPDATE quirky_alarm SET isAlarmOn = :newAlarmState WHERE alarmID = :alarmId")
    fun toggleAlarm(alarmId: Int, newAlarmState: Int)

    /**
     * Updates the snooze state for a specific alarm in the data storage.
     * This function updates the snooze state of a specific alarm identified by the given alarm ID in the data storage.
     * @param alarmId The ID of the alarm to update.
     * @param snoozeStatus The new snooze state to set (true for snooze on, false for snooze off).
     */
    @Query("UPDATE quirky_alarm SET isSnoozeOn =:snoozeStatus WHERE alarmID= :alarmId")
    fun updateSnoozeState(alarmId: Int, snoozeStatus: Boolean)

    /**
     * Retrieves a list of repeat days for a specific alarm from the data storage.
     * This function queries the data storage to retrieve a list of repeat days associated with a specific alarm,
     * identified by the given alarm ID.
     * @param alarmId The ID of the alarm for which to retrieve repeat days.
     * @return A List of Int values representing the repeat days for the alarm (null if not found).
     */
    @Query("SELECT repeatDay from alarm_repeat_entity WHERE alarmID = :alarmId")
    fun getAlarmRepeatDays(alarmId: Int): List<Int>?

    /**
     * Updates the alarm count for a specific alarm in the data storage.
     * This function updates the alarm count of a specific alarm identified by the given alarm ID in the data storage.
     * @param alarmId The ID of the alarm to update.
     * @param alarmCount The new alarm count to set.
     */
    @Query("UPDATE quirky_alarm SET alarmCount = :alarmCount WHERE alarmID = :alarmId")
    fun updateCountAlarm(alarmId: Int, alarmCount: Int)

    /**
     * Retrieves a list of active AlarmModel objects from the data storage.
     * This function queries the data storage to retrieve a list of AlarmModel objects representing active alarms
     * (alarms with isAlarmOn set to 1), ordered by alarmHour and alarmMinutes.
     * @return A List of AlarmModel objects representing active alarms.
     */
    @Query("SELECT * FROM quirky_alarm WHERE isAlarmOn = 1 ORDER BY alarmHour, alarmMinutes")
    fun getActiveAlarms(): List<AlarmModel>

    /**
     * Inserts or replaces an AlarmModel object into the data storage.
     * This function inserts or replaces an AlarmModel object in the data storage. If an alarm with the same ID already exists,
     * it will be replaced with the provided alarm entity.
     * @param entity The AlarmModel object to be added or replaced.
     */
    @Insert(entity = AlarmModel::class, onConflict = OnConflictStrategy.REPLACE)
    fun addAlarm(entity: AlarmModel)

    /**
     * Retrieves the alarm ID for an alarm with a specific hour and minute.
     * This function queries the data storage to retrieve the alarm ID of an alarm with the given hour and minute values.
     * @param hour The hour of the alarm.
     * @param mins The minutes of the alarm.
     * @return The alarm ID associated with the specified hour and minute.
     */
    @Query("SELECT alarmID FROM quirky_alarm WHERE alarmHour = :hour AND alarmMinutes = :mins")
    fun getAlarmId(hour: Int, mins: Int): Int

    /**
     * Deletes an alarm with a specific hour and minute from the data storage.
     * This function deletes an alarm from the data storage based on the provided hour and minute values.
     * @param hour The hour of the alarm to delete.
     * @param mins The minutes of the alarm to delete.
     */
    @Query("DELETE FROM quirky_alarm WHERE alarmHour = :hour AND alarmMinutes = :mins")
    fun deleteAlarm(hour: Int, mins: Int)

    /**
     * Retrieves a list of all AlarmModel objects from the data storage.
     * This function queries the data storage to retrieve a list of all AlarmModel objects representing alarms,
     * ordered by alarmHour and alarmMinutes.
     * @return A List of AlarmModel objects representing all alarms (null if no alarms are found).
     */
    @Query("SELECT * FROM quirky_alarm ORDER BY alarmHour, alarmMinutes")
    fun getAlarms(): List<AlarmModel>?

    /**
     * Updates the date components of an alarm with a specific hour and minute in the data storage.
     * This function updates the date components (day, month, year) of an alarm with the provided hour and minute
     * values in the data storage.
     * @param hour The hour of the alarm to update.
     * @param mins The minutes of the alarm to update.
     * @param newDayOfMonth The new day of the month to set for the alarm.
     * @param newMonth The new month to set for the alarm.
     * @param newYear The new year to set for the alarm.
     */
    @Query("UPDATE quirky_alarm SET alarmDay = :newDayOfMonth, alarmMonth = :newMonth, alarmYear = :newYear WHERE " + "alarmHour = :hour AND alarmMinutes = :mins")
    fun updateAlarmDate(hour: Int, mins: Int, newDayOfMonth: Int, newMonth: Int, newYear: Int)

    /**
     * Toggles the "hasUserChosenDate" state for a specific alarm in the data storage.
     * This function updates the "hasUserChosenDate" state of a specific alarm identified by the given alarm ID in the data storage.
     * @param alarmId The ID of the alarm to toggle.
     * @param newState The new state to set for "hasUserChosenDate" (0 for false, 1 for true).
     */
    @Query("UPDATE quirky_alarm SET hasUserChosenDate = :newState WHERE alarmID = :alarmId")
    fun toggleHasUserChosenDate(alarmId: Int, newState: Int)

    /**
     * Inserts or replaces a RepeatEntity object into the data storage.
     * This function inserts or replaces a RepeatEntity object in the data storage. If a repeat entity with the same ID already exists,
     * it will be replaced with the provided repeat entity.
     * @param repeatEntity The RepeatEntity object to be added or replaced.
     */
    @Insert(entity = RepeatEntity::class, onConflict = OnConflictStrategy.REPLACE)
    fun insertRepeatData(repeatEntity: RepeatEntity)

    /**
     * Retrieves the details of an alarm with a specific hour and minute from the data storage.
     * This function queries the data storage to retrieve the details of an alarm with the given hour and minute values.
     * @param hour The hour of the alarm.
     * @param mins The minutes of the alarm.
     * @return A List of AlarmModel objects representing the details of the alarm.
     */
    @Query("SELECT * FROM quirky_alarm WHERE alarmHour = :hour AND alarmMinutes = :mins")
    fun getAlarmDetails(hour: Int, mins: Int): List<AlarmModel>

    /**
     * Retrieves the number of alarms stored in the data storage.
     * This function queries the data storage to retrieve the count of all alarms.
     * @return The number of alarms stored in the data storage (null if no alarms are found).
     */
    @Query("SELECT COUNT(*) FROM quirky_alarm")
    fun getNumberOfAlarms(): Int?

    /**
     * Retrieves a list of ThemeModel objects from the data storage.
     * This function queries the data storage to retrieve a list of ThemeModel objects representing themes.
     * @return A List of ThemeModel objects.
     */
    @Query("SELECT * FROM theme")
    fun getThemeList(): List<ThemeModel>

    /**
     * Retrieves a list of ThemeModel objects for a specific theme ID from the data storage.
     * This function queries the data storage to retrieve a list of ThemeModel objects representing a specific theme,
     * identified by the given theme ID.
     * @param themeId The ID of the theme to retrieve.
     * @return A List of ThemeModel objects representing the specified theme.
     */
    @Query("SELECT * FROM theme WHERE theme_id=:themeId")
    suspend fun getThemeItem(themeId: Int): List<ThemeModel>

    /**
     * Inserts or replaces a list of ThemeModel objects into the data storage.
     * This function inserts or replaces a list of ThemeModel objects in the data storage. If themes with the same IDs
     * already exist, they will be replaced with the provided theme models.
     * @param themeItem The ArrayList of ThemeModel objects to be added or replaced.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTheme(alarmItem: ArrayList<ThemeModel>)

    /**
     * Retrieves a ThemeModel object for a specific theme ID from the data storage.
     * This function queries the data storage to retrieve a ThemeModel object representing a specific theme,
     * identified by the given theme ID.
     * @param themeId The ID of the theme to retrieve.
     * @return The ThemeModel object representing the specified theme.
     */
    @Query("SELECT * FROM theme WHERE theme_id=:themeId")
    fun getThemeById(themeId: Int): ThemeModel

    /**
     * Retrieves a list of DifficultyModel objects from the data storage.
     * This function queries the data storage to retrieve a list of DifficultyModel objects representing difficulty levels.
     * @return A List of DifficultyModel objects.
     */
    @Query("SELECT * FROM difficulty_level")
    fun getDifficultyList(): List<DifficultyModel>

    /**
     * Retrieves a list of DifficultyModel objects for a specific difficulty ID from the data storage.
     * This function queries the data storage to retrieve a list of DifficultyModel objects representing a specific difficulty level,
     * identified by the given difficulty ID.
     * @param difficultyId The ID of the difficulty level to retrieve.
     * @return A List of DifficultyModel objects representing the specified difficulty level.
     */
    @Query("SELECT * FROM difficulty_level WHERE difficulty_id=:difficultyId")
    fun getDifficultyItem(difficultyId: Int): List<DifficultyModel>

    /**
     * Inserts or replaces a list of DifficultyModel objects into the data storage.
     * This function inserts or replaces a list of DifficultyModel objects in the data storage. If difficulty levels with the same IDs
     * already exist, they will be replaced with the provided difficulty models.
     * @param difficultyModel The ArrayList of DifficultyModel objects to be added or replaced.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertDifficultyLevel(difficultyModel: ArrayList<DifficultyModel>)

    /**
     * Retrieves a DifficultyModel object for a specific difficulty ID from the data storage.
     * This function queries the data storage to retrieve a DifficultyModel object representing a specific difficulty level,
     * identified by the given difficulty ID.
     * @param difficultyId The ID of the difficulty level to retrieve.
     * @return The DifficultyModel object representing the specified difficulty level.
     */
    @Query("SELECT * FROM difficulty_level WHERE difficulty_id=:difficultyId")
    fun getDifficultyLabelById(difficultyId: Int): DifficultyModel
}