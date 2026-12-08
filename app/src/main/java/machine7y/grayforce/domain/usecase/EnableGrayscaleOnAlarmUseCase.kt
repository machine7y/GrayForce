package machine7y.grayforce.domain.usecase

import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.SettingsRepository
import javax.inject.Inject

/** Enables instead of toggling: the alarm may be caught up while the tile is open, and a tap there toggles too. */
class EnableGrayscaleOnAlarmUseCase @Inject constructor(
    private val shouldForceGrayscaleUseCase: ShouldForceGrayscaleUseCase,
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val settingsRepository: SettingsRepository,
) : BaseNoParamUseCase<Boolean>() {

    override suspend fun execute(): Boolean {
        val shouldEnable = shouldForceGrayscaleUseCase()
        if (shouldEnable) deviceSettingsRepository.enableGrayscale()
        // Cleared after enabling, so if enabling fails, the next restore tries again.
        settingsRepository.clearAlarmTriggerTime()

        return shouldEnable
    }
}
