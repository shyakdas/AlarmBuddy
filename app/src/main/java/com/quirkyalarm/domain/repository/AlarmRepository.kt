package com.quirkyalarm.domain.repository

import com.quirkyalarm.domain.model.AlarmGameConfig

/**
 * Repository interface for accessing alarm-related configuration data.
 *
 * This abstraction allows the domain layer to interact with alarm data
 * without knowing where it comes from (local file, remote server, etc.).
 * The actual implementation is provided in the data layer and injected
 * via dependency injection (e.g., Hilt).
 */
interface AlarmRepository {
    /**
     * Retrieves the complete alarm configuration.
     *
     * @return [AlarmGameConfig] containing game settings, character options,
     * user preferences, and UI labels.
     */
    fun getAlarmConfig(): AlarmGameConfig
}
