package com.quirkyalarm.screens.theme.repository

import com.quirkyalarm.base.BaseRepository
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.ThemeModel
import java.util.ArrayList
import javax.inject.Inject

/**
 * Here we will implement @ThemeRepository class,
 * all the data evaluate should be present here
 */
class ThemeRepositoryImpl @Inject constructor(private val dao: QuirkyDao) : BaseRepository(),
    ThemeRepository {

    override suspend fun getThemeData(themeId: Int): ArrayList<ThemeModel> {
        return dao.getThemeItem(themeId = themeId) as ArrayList<ThemeModel>
    }

    override suspend fun getThemeItems(): ArrayList<ThemeModel> {
        return dao.getThemeList() as ArrayList<ThemeModel>
    }
}