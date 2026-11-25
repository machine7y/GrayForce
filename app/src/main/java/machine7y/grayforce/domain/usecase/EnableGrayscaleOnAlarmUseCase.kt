package machine7y.grayforce.domain.usecase

import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import javax.inject.Inject

/** Enables grayscale if it is off and GrayForce is on. Returns `true` if grayscale was enabled. */
class EnableGrayscaleOnAlarmUseCase @Inject constructor(
    private val shouldForceGrayscaleUseCase: ShouldForceGrayscaleUseCase,
    private val switchGrayscaleUseCase: SwitchGrayscaleUseCase,
) : BaseNoParamUseCase<Boolean>() {

    override suspend fun execute(): Boolean {
        if (!shouldForceGrayscaleUseCase()) return false

        switchGrayscaleUseCase()
        return true
    }
}
