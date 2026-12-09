package machine7y.grayforce.domain.usecase

import javax.inject.Inject
import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase

/** Schedules the alarm that turns grayscale back on if grayscale is off and GrayForce is on. */
class ScheduleGrayscaleAlarmIfNeededUseCase @Inject constructor(
    private val shouldForceGrayscaleUseCase: ShouldForceGrayscaleUseCase,
    private val scheduleGrayscaleAlarmUseCase: ScheduleGrayscaleAlarmUseCase,
) : BaseNoParamUseCase<Unit>() {

    override suspend fun execute() {
        if (!shouldForceGrayscaleUseCase()) return

        scheduleGrayscaleAlarmUseCase()
    }
}
