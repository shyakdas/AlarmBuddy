package com.quirkyalarm.utils

class QuirkyAlarmEvent {

    companion object {
        const val TYPE: String = "Type"
        const val CLICK: String = "Click"

        // Home
        const val ADD_ALARM: String = "AddAlarm"
        const val PRIVACY_POLICY: String = "PrivacyPolicy"
        const val RATE_US: String = "RateUs"
        const val ALARM_TAP: String = "AlarmTap"
        const val ALARM_TIME: String = "AlarmTime"
        const val ALARM_DIFFICULTY_LEVEL = "AlarmDifficultyLabel"
        const val ALARM_THEME = "AlarmTheme"
        const val ALARM_CLOCK = "AlarmClock"
        const val ALARM_ANIMATION = "AlarmAnimation"
        const val ALARM_DIFFICULTY = "AlarmDifficulty"
        const val ALARM_REPEAT = "AlarmRepeat"
        const val ALARM_LABEL = "AlarmLabel"
        const val ALARM_SNOOZE = "AlarmSnooze"
        const val SAVE_ALARM = "SaveAlarm"
        const val ON_ALARM_TIME_SET = "OnAlarmTimeSet"
        const val ON_CANCEL_CLOCK = "OnCancelClock"
        const val ANIMATION_TAB_CHANGE = "AnimationTabChange"
        const val ANIMATION_TAB_CHANGE_NAME = "AnimationTabChange"
        const val TUNE_MUTE = "TuneMute"
        const val ACTIVATE_ANIMATION = "ActivateAnimation"
        const val DIFFICULTY_TAB_CHANGE = "DifficultyTabChange"
        const val DIFFICULTY_TAB_CHANGE_NAME = "DifficultyTabChangeName"
        const val ACTIVATE_DIFFICULTY = "ActivateDifficulty"
        const val REPEAT_DAYS_SELECT = "RepeatDaysSelect"
        const val REPEAT_DAYS_STATUS = "RepeatDaysStatus"
        const val SAVE_ALARM_NOTE = "SaveAlarmNote"
        const val CANCEL_ALARM_NOTE = "CancelAlarmNote"
        const val UPDATE_ALARM = "UpdateAlarm"
        const val DELETE_ALARM = "DeleteAlarm"
        const val WRONG_TAP_IN_NOTIFICATION = "WrongTapInNotification"
        const val CORRECT_TAP_IN_NOTIFICATION = "CorrectTapInNotification"
        const val SNOOZE_ALARM = "SnoozeAlarm"
        const val ALARM_OFF = "AlarmOff"
        const val ALARM_TOGGLE_STATUS = "AlarmToogleStatus"
        const val DISMISS_ALARM = "DismissAlarmFromNotification"
        const val ALARM_BACKGROUND_RINGING_NOTIFICATION = "AlarmBackgroundRingingNotification"
        const val BACKGROUND_MUSIC = "BACKGROUND_MUSIC"
        const val ON_SUCCESS_ALARM_RECEIVE = "OnSuccessAlarmReceive"
    }
}