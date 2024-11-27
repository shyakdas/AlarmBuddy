package com.quirkyalarm.screens.intro.repository

/**
 * Introduction repository is responsible to add all the data before
 * user move to home activity
 * This will help to optimize to code
 *
 * In this stage we are adding all the data into our database
 * Data stored in database:-
 * 1. Theme data
 * 2. Difficulty data
 * 3. Repeat data
 * 4. Snooze data
 */
interface IntroductionRepository {

    /**
     * Adding all theme related data into database
     */
    suspend fun initThemeData()

    /**
     * Adding all difficulty related data into database
     */
    suspend fun initDifficultData()

    suspend fun addRepeatData()

    suspend fun addSnoozeData()
}