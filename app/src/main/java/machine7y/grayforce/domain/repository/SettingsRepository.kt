package machine7y.grayforce.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    suspend fun setDelay(newDelay: Int)

    fun delayFlow(): Flow<Int>

    suspend fun setGrayForceEnabled(isEnabled: Boolean)

    fun grayForceEnabledFlow(): Flow<Boolean>

    suspend fun setAlarmTriggerTime(triggerTimeMillis: Long)

    suspend fun clearAlarmTriggerTime()

    /** Trigger time of the pending alarm, wall-clock millis since the epoch; `null` when no alarm is pending. */
    fun alarmTriggerTimeFlow(): Flow<Long?>

    suspend fun setBackgroundWorkInfoViewed()

    fun backgroundWorkInfoViewedFlow(): Flow<Boolean>
}
