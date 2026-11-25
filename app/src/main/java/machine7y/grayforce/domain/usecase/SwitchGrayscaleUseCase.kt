package machine7y.grayforce.domain.usecase

import kotlinx.coroutines.flow.first
import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.SettingsRepository
import javax.inject.Inject

/** Toggles grayscale. Turning it off while GrayForce is on schedules the alarm that turns it back on. */
class SwitchGrayscaleUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val scheduleGrayscaleAlarmUseCase: ScheduleGrayscaleAlarmUseCase,
) : BaseNoParamUseCase<Unit>() {

    override suspend fun execute() {
        if (deviceSettingsRepository.isGrayscaleEnabled() && settingsRepository.grayForceEnabledFlow().first()) {
            scheduleGrayscaleAlarmUseCase()
        }
        deviceSettingsRepository.toggleGrayscale()
    }
}
