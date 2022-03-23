package com.quirkyalarm.screens.theme.repository

import com.quirkyalarm.model.ThemeModel
import java.util.ArrayList

/**
 * This is the theme repository
 * All the theme related call should present here
 */
interface ThemeRepository {

    /**
     * This method will return list of theme from the database with respect to theme id
     */
    suspend fun getThemeData(themeId: Int): ArrayList<ThemeModel>

    /**
     * This method will return list of themes
     * For now we have three themes
     * Quirky party, Workout Ham, Happy Penguin
     */
    suspend fun getThemeItems(): ArrayList<ThemeModel>
}