package machine7y.grayforce.data.repository

import kotlinx.coroutines.flow.first
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.GrayscaleSwitchRepository
import machine7y.grayforce.domain.repository.SettingsRepository
import machine7y.grayforce.domain.scheduler.AlarmScheduler
import javax.inject.Inject

private const val MILLIS_IN_ONE_SECOND = 1000L

class GrayscaleSwitchRepositoryImpl @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val alarmScheduler: AlarmScheduler,
) : GrayscaleSwitchRepository {

    override suspend fun switchGrayscale() {
        beforeSwitchLaunchAlarmIfNeeded()
        deviceSettingsRepository.toggleGrayscale()
    }

    override suspend fun launchAlarmIfNeeded() {
        if (!shouldForceGrayscale()) return

        scheduleAlarm()
    }

    override suspend fun enableGrayscaleOnAlarm(): Boolean {
        if (!shouldForceGrayscale()) return false

        switchGrayscale()
        return true
    }

    private suspend fun beforeSwitchLaunchAlarmIfNeeded() {
        if (!deviceSettingsRepository.isGrayscaleEnabled()) return
        if (!settingsRepository.grayForceEnabledFlow().first()) return

        scheduleAlarm()
    }

    private suspend fun shouldForceGrayscale(): Boolean =
        !deviceSettingsRepository.isGrayscaleEnabled() && settingsRepository.grayForceEnabledFlow().first()

    private suspend fun scheduleAlarm() {
        alarmScheduler.scheduleAlarm(settingsRepository.delayFlow().first() * MILLIS_IN_ONE_SECOND)
    }
}
