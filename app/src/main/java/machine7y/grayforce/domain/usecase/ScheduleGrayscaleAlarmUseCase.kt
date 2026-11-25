package machine7y.grayforce.domain.usecase

import kotlinx.coroutines.flow.first
import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import machine7y.grayforce.domain.repository.SettingsRepository
import machine7y.grayforce.domain.scheduler.AlarmScheduler
import javax.inject.Inject

private const val MILLIS_IN_ONE_SECOND = 1000L

/** Schedules the alarm that turns grayscale back on after the delay from the settings. */
class ScheduleGrayscaleAlarmUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: AlarmScheduler,
) : BaseNoParamUseCase<Unit>() {

    override suspend fun execute() {
        alarmScheduler.scheduleAlarm(settingsRepository.delayFlow().first() * MILLIS_IN_ONE_SECOND)
    }
}
