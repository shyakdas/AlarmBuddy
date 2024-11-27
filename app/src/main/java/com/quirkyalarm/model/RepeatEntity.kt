package com.quirkyalarm.model

import androidx.room.Entity
import androidx.room.ForeignKey

<<<<<<< Updated upstream
=======
/**
 *
 */
>>>>>>> Stashed changes
@Entity(
    tableName = "alarm_repeat_entity",
    primaryKeys = ["alarmID", "repeatDay"],
    foreignKeys = [ForeignKey(
        entity = AlarmModel::class,
        parentColumns = ["alarmID"],
        childColumns = ["alarmID"],
        onDelete = ForeignKey.CASCADE,
        onUpdate = ForeignKey.CASCADE
    )]
)
class RepeatEntity(
    /**
     * The unique id of the alarm. Follows from [AlarmModel].
     */
    var alarmID: Int,
    /**
     * The day on which the alarm is to be repeated. Follows [java.time.DayOfWeek] enum.
     */
    var repeatDay: Int
)
