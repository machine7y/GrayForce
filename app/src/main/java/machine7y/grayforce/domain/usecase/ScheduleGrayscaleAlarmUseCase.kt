package machine7y.grayforce.domain.usecase

import kotlinx.coroutines.flow.first
import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import machine7y.grayforce.domain.repository.SettingsRepository
import machine7y.grayforce.domain.scheduler.AlarmScheduler
import java.time.Clock
import javax.inject.Inject

private const val MILLIS_IN_ONE_SECOND = 1000L

/**
 * Schedules the alarm that turns grayscale back on after the delay from the settings.
 *
 * The trigger time is stored first: the system drops alarms on reboot and force stop, and some vendors stop the app
 * in the background, so [RestoreGrayscaleAlarmUseCase] needs it to schedule the alarm again or catch it up.
 */
class ScheduleGrayscaleAlarmUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: AlarmScheduler,
    private val clock: Clock,
) : BaseNoParamUseCase<Unit>() {

    override suspend fun execute() {
        val triggerTimeMillis = clock.millis() + settingsRepository.delayFlow().first() * MILLIS_IN_ONE_SECOND

        settingsRepository.setAlarmTriggerTime(triggerTimeMillis)
        alarmScheduler.scheduleAlarm(triggerTimeMillis)
    }
}
