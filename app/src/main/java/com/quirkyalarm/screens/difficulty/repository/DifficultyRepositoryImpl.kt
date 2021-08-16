package com.quirkyalarm.screens.difficulty.repository

import com.quirkyalarm.base.BaseRepository
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.DifficultyModel
import java.util.*
import javax.inject.Inject

/**
 * Here we will implement @DifficultyRepository class,
 * Data manipulation should present here
 */
class DifficultyRepositoryImpl @Inject constructor(private val dao: QuirkyDao) : BaseRepository(),
    DifficultyRepository {

    override suspend fun getDifficultyData(difficultyId: Int): ArrayList<DifficultyModel> {
        return dao.getDifficultyItem(difficultyId = difficultyId) as ArrayList<DifficultyModel>
    }

    override suspend fun getDifficultyState(): List<DifficultyModel> {
        return dao.getDifficultyList()
    }
}