package com.quirkyalarm.screens.theme.repository

import com.quirkyalarm.model.ThemeModel
import java.util.ArrayList

interface ThemeRepository {

    suspend fun getThemeData(themeId: Int): ArrayList<ThemeModel>
}