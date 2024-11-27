package com.quirkyalarm.screens.difficulty.repository

import com.quirkyalarm.model.DifficultyModel
import java.util.ArrayList

/**
 * This is the difficulty repository
 * All the difficulty related call should present here
 */
interface DifficultyRepository {

    /**
     * This method will return number of difficulty data according to difficulty Id
     */
    suspend fun getDifficultyData(difficultyId: Int): ArrayList<DifficultyModel>

    /**
     * This method will return number of difficulty items
     * Currently we have three type of difficulty states
     * Easy, Medium,Hard
     */
    suspend fun getDifficultyState(): List<DifficultyModel>
}