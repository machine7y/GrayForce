package machine7y.grayforce.domain.usecase

import kotlinx.coroutines.flow.first
import machine7y.grayforce.domain.base.usecase.BaseNoParamUseCase
import machine7y.grayforce.domain.repository.SettingsRepository
import machine7y.grayforce.domain.scheduler.AlarmScheduler
import java.time.Clock
import javax.inject.Inject

/** For an alarm the system may have dropped: on reboot, app update, force stop or by a vendor's battery saver. */
class RestoreGrayscaleAlarmUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: AlarmScheduler,
    private val enableGrayscaleOnAlarmUseCase: EnableGrayscaleOnAlarmUseCase,
    private val clock: Clock,
) : BaseNoParamUseCase<Unit>() {

    override suspend fun execute() {
        val triggerTimeMillis = settingsRepository.alarmTriggerTimeFlow().first() ?: return

        if (triggerTimeMillis <= clock.millis()) {
            enableGrayscaleOnAlarmUseCase()
        } else {
            alarmScheduler.scheduleAlarm(triggerTimeMillis)
        }
    }
}
