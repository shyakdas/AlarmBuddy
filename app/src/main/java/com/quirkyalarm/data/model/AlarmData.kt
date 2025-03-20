package com.quirkyalarm.data.model

import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

class AlarmData {

    /**
     * Get whether the alarm is switched on or off.
     *
     * @return `true` if the alarm is on, otherwise `false`.
     */
    /**
     * Set whether the alarm is switched on or off.
     *
     * @param switchedOn Pass `true` if the alarm is on, otherwise `false`.
     */
    var isSwitchedOn: Boolean
    /**
     * Get the alarm date and time.
     *
     * @return The date and time of the alarm. Returns null in case of repetitive alarms.
     */
    /**
     * Set the alarm date and time.
     *
     * @param alarmDateTime A [LocalDateTime] object representing the alarm date and time. May be null if repeat is on.
     */
    var alarmDateTime: LocalDateTime?
    /**
     * Get the alarm time.
     *
     * @return A [LocalTime] object representing the alarm time. Will never be null.
     */
    /**
     * Set the alarm time.
     *
     * @param alarmTime A [LocalTime] object representing the alarm time. Cannot be null.
     */
    var alarmTime: LocalTime
    /**
     * Get the alarm type.
     *
     * @return One of [ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY], [ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY] or [ ][ConstantsAndStatics.ALARM_TYPE_SOUND_AND_VIBRATE].
     */
    /**
     * Set the alarm type.
     *
     * @param alarmType One of [ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY], [ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY] or [                  ][ConstantsAndStatics.ALARM_TYPE_SOUND_AND_VIBRATE].
     */
    var alarmType: Int
    /**
     * Get whether the alarm will repeat.
     *
     * @return `true` if repeat is on, otherwise `false`.
     */
    /**
     * Sets whether repeat is on.
     *
     * @param repeatOn Pass `true` if repeat is on, otherwise `false`.
     */
    var isRepeatOn: Boolean
    /**
     * Get the days on which the alarm will repeat.
     *
     * @return An `ArrayList` containing the days on which the alarm will repeat. Must follow [java.time.DayOfWeek] enum. May be null in
     * case repeat
     * is off.
     */
    /**
     * Set the days on which the alarm is to be repeated.
     *
     * @param repeatDays An `ArrayList` containing the days on which the alarm will repeat. Must follow [java.time.DayOfWeek] enum. May
     * be null in case repeat is off.
     */
    var repeatDays: ArrayList<Int>?
    /**
     * Get the alarm message. May be `null`.
     *
     * @return Same as in description.
     */
    /**
     * Set the alarm message.
     *
     * @param alarmMessage The alarm message. May be `null`.
     */
    var alarmMessage: String?
    var alarmCount = 0
        private set

    /**
     * Use this constructor if repeat is OFF for the alarm.
     *
     * @param isSwitchedOn  Whether alarm is switched on.
     * @param alarmDateTime A [LocalDateTime] object representing the date and time of the alarm. Cannot be null.
     * @param alarmType     One of [ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY], [ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY] or [                      ][ConstantsAndStatics.ALARM_TYPE_SOUND_AND_VIBRATE].
     * @param alarmMessage  The alarm message. May be `null`.
     */
    constructor(
        isSwitchedOn: Boolean,
        alarmDateTime: LocalDateTime,
        alarmType: Int,
        alarmMessage: String?,
        mCountAlarm: Int
    ) {
        this.isSwitchedOn = isSwitchedOn
        this.alarmDateTime = alarmDateTime
        this.alarmType = alarmType
        isRepeatOn = false
        repeatDays = null
        alarmTime = alarmDateTime.toLocalTime()
        this.alarmMessage = alarmMessage
        alarmCount = mCountAlarm
    }

    /**
     * Use this constructor if repeat is ON.
     *
     * @param isSwitchedOn Whether alarm is switched on.
     * @param alarmTime    A [LocalTime] object representing the time of the alarm. Must not be null.
     * @param alarmType    One of [ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY], [ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY] or [                     ][ConstantsAndStatics.ALARM_TYPE_SOUND_AND_VIBRATE].
     * @param repeatDays   An `ArrayList` containing the days in which the alarm is to be repeated. Follows [java.time.DayOfWeek]
     * enum. Cannot
     * be null.
     * @param alarmMessage The alarm message. May be `null`.
     */
    constructor(
        isSwitchedOn: Boolean, alarmTime: LocalTime, alarmType: Int, alarmMessage: String?,
        repeatDays: ArrayList<Int>, alarmCount: Int
    ) {
        this.isSwitchedOn = isSwitchedOn
        this.alarmTime = alarmTime
        this.alarmType = alarmType
        isRepeatOn = true
        this.repeatDays = repeatDays
        this.alarmMessage = alarmMessage
        alarmDateTime = null
        this.alarmCount = alarmCount
    }

    fun setCountAlarm(countAlarm: Int) {
        alarmCount = countAlarm
    }
}
