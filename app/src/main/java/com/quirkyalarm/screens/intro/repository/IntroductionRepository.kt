package com.quirkyalarm.screens.intro.repository

interface IntroductionRepository {

    suspend fun initThemeData()

    suspend fun initDifficultData()
}