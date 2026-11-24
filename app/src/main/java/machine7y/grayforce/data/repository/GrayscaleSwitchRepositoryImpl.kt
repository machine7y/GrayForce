package machine7y.grayforce.data.repository

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.service.quicksettings.TileService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import machine7y.grayforce.AlertReceiver
import machine7y.grayforce.MainTileService
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.GrayscaleSwitchRepository
import machine7y.grayforce.domain.repository.SettingsRepository
import javax.inject.Inject

private const val MILLIS_IN_ONE_SECOND = 1000
private const val ALERT_REQUEST_CODE = 1
private const val MAIN_TILE_SERVICE_UPDATE_DELAY_MILLIS = 100L

class GrayscaleSwitchRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val deviceSettingsRepository: DeviceSettingsRepository,
) : GrayscaleSwitchRepository {

    override suspend fun switchGrayscale(shouldUpdateMainTileService: Boolean) {
        beforeSwitchLaunchAlarmIfNeeded()
        deviceSettingsRepository.toggleGrayscale()

        if (shouldUpdateMainTileService) {
            delay(MAIN_TILE_SERVICE_UPDATE_DELAY_MILLIS)
            TileService.requestListeningState(context, ComponentName(context, MainTileService::class.java))
        }
    }

    override suspend fun launchAlarmIfNeeded() {
        if (deviceSettingsRepository.isGrayscaleEnabled()) return
        if (!settingsRepository.grayForceEnabledFlow().first()) return

        setupAlarm(getDelayInMillis())
    }

    private suspend fun beforeSwitchLaunchAlarmIfNeeded() {
        if (!deviceSettingsRepository.isGrayscaleEnabled()) return
        if (!settingsRepository.grayForceEnabledFlow().first()) return

        setupAlarm(getDelayInMillis())
    }

    private suspend fun getDelayInMillis(): Int = settingsRepository.delayFlow().first() * MILLIS_IN_ONE_SECOND

    private fun setupAlarm(delayInMillis: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AlertReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            /* context = */ context,
            /* requestCode = */ ALERT_REQUEST_CODE,
            /* intent = */ intent,
            /* flags = */ PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val triggerAt = System.currentTimeMillis() + delayInMillis

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } catch (_: SecurityException) {
            // Exact alarm permission was revoked (Android 12+): fall back to an inexact alarm that may fire later.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }
}
