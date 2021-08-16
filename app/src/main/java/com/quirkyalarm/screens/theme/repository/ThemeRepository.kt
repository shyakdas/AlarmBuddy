package com.quirkyalarm.screens.theme.repository

import com.quirkyalarm.model.ThemeModel
import java.util.ArrayList

/**
 * This is the theme repository
 * All the theme related call should present here
 */
interface ThemeRepository {

    suspend fun getThemeData(themeId: Int): ArrayList<ThemeModel>
}