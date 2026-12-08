package machine7y.grayforce.domain.usecase

import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import machine7y.grayforce.domain.model.BackgroundWorkCheck
import machine7y.grayforce.domain.model.BackgroundWorkStatus
import machine7y.grayforce.domain.repository.BackgroundWorkRepository
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import javax.inject.Inject

class GetBackgroundWorkStatusUseCase @Inject constructor(
    private val backgroundWorkRepository: BackgroundWorkRepository,
    private val deviceSettingsRepository: DeviceSettingsRepository,
) : BaseNoParamUseCase<BackgroundWorkStatus>() {

    override suspend fun execute(): BackgroundWorkStatus {
        val vendor = backgroundWorkRepository.deviceVendor()
        val checkMap = buildMap {
            put(BackgroundWorkCheck.EXACT_ALARMS, deviceSettingsRepository.canScheduleExactAlarms())
            put(BackgroundWorkCheck.BACKGROUND_ACTIVITY, backgroundWorkRepository.isBackgroundActivityAllowed())
            // Exact alarms fire in Doze anyway: the exemption matters only to shells that stop apps on their own.
            if (vendor.hasOwnBackgroundRestrictions) {
                put(BackgroundWorkCheck.BATTERY_OPTIMIZATION, backgroundWorkRepository.isIgnoringBatteryOptimizations())
            }
        }

        return BackgroundWorkStatus(
            vendor = vendor,
            checkMap = checkMap,
        )
    }
}
