package machine7y.grayforce.domain.usecase

import kotlinx.coroutines.flow.first
import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.SettingsRepository
import javax.inject.Inject

/** Returns `true` when grayscale is off and GrayForce is on, so grayscale has to be turned back on. */
class ShouldForceGrayscaleUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val deviceSettingsRepository: DeviceSettingsRepository,
) : BaseNoParamUseCase<Boolean>() {

    override suspend fun execute(): Boolean =
        !deviceSettingsRepository.isGrayscaleEnabled() && settingsRepository.grayForceEnabledFlow().first()
}
