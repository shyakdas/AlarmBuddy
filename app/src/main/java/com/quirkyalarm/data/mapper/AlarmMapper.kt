package com.quirkyalarm.data.mapper

import com.quirkyalarm.data.model.*
import com.quirkyalarm.domain.model.*

/**
 * Extension functions to map data layer DTOs to domain layer models.
 *
 * These mappers are part of the clean architecture separation of concerns.
 * They convert raw data fetched from local/remote sources (DTOs) into domain-specific
 * models that are safe and meaningful for business logic and UI layers.
 */

/**
 * Maps [AlarmGameConfigDto] to [AlarmGameConfig].
 */
fun AlarmGameConfigDto.toDomain(): AlarmGameConfig {
    // Convert the nested DTOs to domain models
    return AlarmGameConfig(
        alarmTime = alarmTime,
        gameOptions = gameOptions.toDomain(),
        gameCharacters = gameCharacters.mapValues { entry ->
            entry.value.map { it.toDomain() }
        },
        otherOptions = otherOptions.toDomain(),
        buttons = buttons.toDomain()
    )
}

/**
 * Maps [GameOptionsDto] to [GameOptions].
 */
fun GameOptionsDto.toDomain(): GameOptions {
    // Convert the nested DTOs to domain models
    return GameOptions(
        chooseYourBuddy = chooseYourBuddy.map { it.toDomain() },
        pickAGame = pickAGame.map { it.toDomain() },
        setDifficulty = setDifficulty.map { it.toDomain() },
        gamePreview = gamePreview.toDomain()
    )
}

/**
 * Maps [ChoiceDto] to [Choice].
 */
fun ChoiceDto.toDomain(): Choice {
    // Convert the DTO to a domain model
    return Choice(
        id = id,
        name = name,
        icon = icon,
        isSelected = isSelected
    )
}

/**
 * Maps [DifficultyDto] to [Difficulty].
 */
fun DifficultyDto.toDomain(): Difficulty {
    // Convert the DTO to a domain model
    return Difficulty(
        id = id,
        name = name,
        gridSize = gridSize,
        isSelected = isSelected
    )
}

/**
 * Maps [GamePreviewDto] to [GamePreview].
 */
fun GamePreviewDto.toDomain(): GamePreview {
    // Convert the DTO to a domain model
    return GamePreview(
        title = title,
        instruction = instruction,
        buttonText = buttonText,
        adjustDifficultyText = adjustDifficultyText
    )
}

/**
 * Maps [CharacterDto] to [Character].
 */
fun CharacterDto.toDomain(): Character {
    // Convert the DTO to a domain model
    return Character(
        id = id,
        resource = resource
    )
}

/**
 * Maps [OtherOptionsDto] to [OtherOptions].
 */
fun OtherOptionsDto.toDomain(): OtherOptions {
    // Convert the nested DTOs to domain models
    return OtherOptions(
        volume = volume.toDomain(),
        repeatDays = repeatDays.map { it.toDomain() },
        snoozeOptions = snoozeOptions.map { it.toDomain() },
        label = label
    )
}

/**
 * Maps [VolumeDto] to [Volume].
 */
fun VolumeDto.toDomain(): Volume {
    // Convert the DTO to a domain model
    return Volume(
        value = value,
        adjustable = adjustable
    )
}

/**
 * Maps [RepeatDayDto] to [RepeatDay].
 */
fun RepeatDayDto.toDomain(): RepeatDay {
    // Convert the DTO to a domain model
    return RepeatDay(
        day = day,
        isSelected = isSelected
    )
}

/**
 * Maps [SnoozeOptionDto] to [SnoozeOption].
 */
fun SnoozeOptionDto.toDomain(): SnoozeOption {
    // Convert the DTO to a domain model
    return SnoozeOption(
        time = time,
        isSelected = isSelected
    )
}

/**
 * Maps [ButtonsDto] to [Buttons].
 */
fun ButtonsDto.toDomain(): Buttons {
    // Convert the DTO to a domain model
    return Buttons(
        saveAlarm = saveAlarm
    )
}

