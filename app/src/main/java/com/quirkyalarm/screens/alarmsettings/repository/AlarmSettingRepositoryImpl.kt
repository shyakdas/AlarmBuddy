package com.quirkyalarm.screens.alarmsettings.repository

import com.quirkyalarm.base.BaseRepository
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.*
import javax.inject.Inject

class AlarmSettingRepositoryImpl @Inject constructor(private val dao: QuirkyDao) : BaseRepository(),
    AlarmSettingRepository {

    override suspend fun deleteAlarm(hour: Int, mins: Int) {
        dao.deleteAlarm(hour,mins)
    }

    override suspend fun getSnoozeData(): List<SnoozeModel> {
        return emptyList()
    }

    override suspend fun getRepeatData(): List<RepeatModel> {
        return emptyList()
    }

    override suspend fun getThemeById(themeId: Int): ThemeModel {
        return dao.getThemeById(themeId = themeId)
    }

    override suspend fun getDifficultyById(difficultyId: Int): DifficultyModel {
        return dao.getDifficultyLabelById(difficultyId = difficultyId)
    }
}