package com.quirkyalarm.data.model

/**
 * Data Transfer Object representing the full alarm configuration,
 * typically loaded from a local asset (e.g., JSON file).
 */
data class AlarmGameConfigDto(
    val alarmTime: String,
    val gameOptions: GameOptionsDto,
    val gameCharacters: Map<String, List<CharacterDto>>,
    val otherOptions: OtherOptionsDto,
    val buttons: ButtonsDto
)

/**
 * DTO representing the game options section of the alarm configuration.
 */
data class GameOptionsDto(
    val chooseYourBuddy: List<ChoiceDto>,
    val pickAGame: List<ChoiceDto>,
    val setDifficulty: List<DifficultyDto>,
    val gamePreview: GamePreviewDto
)

/**
 * DTO representing a selectable option (e.g., buddy or game type).
 */
data class ChoiceDto(
    val id: String,
    val name: String,
    val icon: String,
    val isSelected: Boolean
)

/**
 * DTO representing a difficulty level option in the game.
 */
data class DifficultyDto(
    val id: String,
    val name: String,
    val gridSize: Int,
    val isSelected: Boolean
)

/**
 * DTO containing preview information for the selected game.
 */
data class GamePreviewDto(
    val title: String,
    val instruction: String,
    val buttonText: String,
    val adjustDifficultyText: String
)

/**
 * DTO representing a character in the game, identified by an ID and a drawable resource name.
 */
data class CharacterDto(
    val id: String,
    val resource: String
)

/**
 * DTO for the "Other Options" section in the alarm configuration.
 */
data class OtherOptionsDto(
    val volume: VolumeDto,
    val repeatDays: List<RepeatDayDto>,
    val snoozeOptions: List<SnoozeOptionDto>,
    val label: String
)

/**
 * DTO representing the volume setting and whether it's adjustable.
 */
data class VolumeDto(
    val value: String,
    val adjustable: Boolean
)

/**
 * DTO representing a single day of the week for repeat configuration.
 */
data class RepeatDayDto(
    val day: String,
    val isSelected: Boolean
)

/**
 * DTO representing an individual snooze option with a time label.
 */
data class SnoozeOptionDto(
    val time: String,
    val isSelected: Boolean
)

/**
 * DTO for the UI buttons in the alarm screen (e.g., "Save Alarm").
 */
data class ButtonsDto(
    val saveAlarm: String
)
