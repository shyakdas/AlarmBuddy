package com.quirkyalarm.data.repository

import com.quirkyalarm.data.local.AlarmLocalDataSource
import com.quirkyalarm.data.mapper.toDomain
import com.quirkyalarm.domain.model.AlarmGameConfig
import com.quirkyalarm.domain.repository.AlarmRepository

/**
 * Implementation of [AlarmRepository] that retrieves alarm configuration
 * from a local data source (e.g., assets or file storage).
 *
 * This class acts as the data layer's bridge to the domain layer,
 * converting raw DTOs to domain models using mappers, and encapsulating
 * the details of data retrieval so the domain/use case layer doesn't need to know.
 *
 * @param localDataSource Provides access to the locally stored alarm configuration data.
 */
class AlarmRepositoryImpl(
    private val localDataSource: AlarmLocalDataSource
) : AlarmRepository {

    /**
     * Loads the alarm configuration from the local source,
     * converts it to a domain model, and returns it.
     *
     * @return [AlarmGameConfig] representing the fully mapped configuration.
     */
    override fun getAlarmConfig(): AlarmGameConfig {
        // Retrieve the alarm configuration from the local data source
        return localDataSource.getAlarmConfig().toDomain()
    }
}
