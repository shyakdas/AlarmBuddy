package com.quirkyalarm.domain.model

/**
 * Represents the full configuration for an alarm, including game options,
 * characters, user settings, and UI text.
 */
data class AlarmGameConfig(
    val alarmTime: String,
    val gameOptions: GameOptions,
    val gameCharacters: Map<String, List<Character>>,
    val otherOptions: OtherOptions,
    val buttons: Buttons
)


/**
 * Represents the configurable game options within an alarm.
 */
data class GameOptions(
    val chooseYourBuddy: List<Choice>,
    val pickAGame: List<Choice>,
    val setDifficulty: List<Difficulty>,
    val gamePreview: GamePreview
)

/**
 * A generic selectable option such as buddy or game type.
 */
data class Choice(val id: String, val name: String, val icon: String, val isSelected: Boolean)

/**
 * Represents a difficulty level with an associated grid size.
 */
data class Difficulty(val id: String, val name: String, val gridSize: Int, val isSelected: Boolean)

/**
 * Preview information for the selected game, shown to the user.
 */
data class GamePreview(val title: String, val instruction: String, val buttonText: String, val adjustDifficultyText: String)

/**
 * Represents a single character that can be used in the game.
 */
data class Character(val id: String, val resource: String)

/**
 * Represents miscellaneous user-configurable alarm options.
 */
data class OtherOptions(
    val volume: Volume,
    val repeatDays: List<RepeatDay>,
    val snoozeOptions: List<SnoozeOption>,
    val label: String
)

/**
 * Represents the volume level and whether it is adjustable.
 */
data class Volume(val value: String, val adjustable: Boolean)

/**
 * Represents a single day in a repeat schedule.
 */
data class RepeatDay(val day: String, val isSelected: Boolean)

/**
 * Represents an option for snoozing the alarm.
 */
data class SnoozeOption(val time: String, val isSelected: Boolean)

/**
 * Represents UI labels for action buttons like "Save Alarm".
 */
data class Buttons(val saveAlarm: String)