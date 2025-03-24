package com.quirkyalarm.domain.usecase

import com.quirkyalarm.domain.model.AlarmGameConfig
import com.quirkyalarm.domain.repository.AlarmRepository

/**
 * Use case for retrieving the complete alarm configuration.
 *
 * This class follows the Clean Architecture principle of keeping
 * business logic within the domain layer, separated from data and UI.
 * It interacts with the [AlarmRepository] to obtain alarm-related data.
 *
 * Typically used by ViewModels to trigger data loading.
 *
 * @property repository The repository that provides the alarm configuration.
 */
class GetAlarmConfigUseCase(
    private val repository: AlarmRepository
) {
    /**
     * Invokes the use case and returns the [AlarmGameConfig].
     *
     * @return A fully mapped [AlarmGameConfig] object containing all alarm settings.
     */
    operator fun invoke(): AlarmGameConfig {
        // Delegate the retrieval of the alarm configuration to the repository
        return repository.getAlarmConfig()
    }
}
