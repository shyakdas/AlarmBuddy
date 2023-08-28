package com.quirkyalarm.screens.nextGen.intro.repository

/**
 * Interface for the repository that handles data related to the NgIntro flow.
 */
interface NgIntroductionRepository {

    /**
     * Initializes theme data, possibly by fetching it from a data source.
     *
     * @throws Exception if there is an error during data initialization.
     */
    suspend fun initThemeData()

    /**
     * Initializes difficulty data, possibly by fetching it from a data source.
     *
     * @throws Exception if there is an error during data initialization.
     */
    suspend fun initDifficultData()
}