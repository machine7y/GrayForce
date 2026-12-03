package machine7y.grayforce.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.SettingsRepository
import javax.inject.Inject

private const val SWITCH_TIMEOUT_MILLIS = 3_000L

/**
 * Toggles grayscale. Turning it off while GrayForce is on schedules the alarm that turns it back on.
 *
 * Throws TimeoutCancellationException after [SWITCH_TIMEOUT_MILLIS]. The timeout interrupts only the stored settings
 * reads, not the blocking device calls, and may fire after grayscale has already been toggled.
 */
class SwitchGrayscaleUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val scheduleGrayscaleAlarmUseCase: ScheduleGrayscaleAlarmUseCase,
) : BaseNoParamUseCase<Unit>() {

    override suspend fun execute() {
        withTimeout(SWITCH_TIMEOUT_MILLIS) {
            if (deviceSettingsRepository.isGrayscaleEnabled() && settingsRepository.grayForceEnabledFlow().first()) {
                scheduleGrayscaleAlarmUseCase()
            }
            deviceSettingsRepository.toggleGrayscale()
        }
    }
}
