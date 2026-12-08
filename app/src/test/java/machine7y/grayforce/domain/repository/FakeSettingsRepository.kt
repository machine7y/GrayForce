package machine7y.grayforce.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import machine7y.grayforce.domain.DEFAULT_DELAY
import machine7y.grayforce.domain.DEFAULT_GRAY_FORCE_ENABLED

class FakeSettingsRepository(
    delay: Int = DEFAULT_DELAY,
    isGrayForceEnabled: Boolean = DEFAULT_GRAY_FORCE_ENABLED,
    alarmTriggerTimeMillis: Long? = null,
    isBackgroundWorkInfoViewed: Boolean = false,
) : SettingsRepository {

    private val delayStateFlow = MutableStateFlow(delay)
    private val grayForceEnabledStateFlow = MutableStateFlow(isGrayForceEnabled)
    private val alarmTriggerTimeStateFlow = MutableStateFlow(alarmTriggerTimeMillis)
    private val backgroundWorkInfoViewedStateFlow = MutableStateFlow(isBackgroundWorkInfoViewed)

    /** Every value passed to [setDelay], in call order. */
    val savedDelayList = mutableListOf<Int>()

    val delay: Int get() = delayStateFlow.value
    val isGrayForceEnabled: Boolean get() = grayForceEnabledStateFlow.value
    val alarmTriggerTimeMillis: Long? get() = alarmTriggerTimeStateFlow.value
    val isBackgroundWorkInfoViewed: Boolean get() = backgroundWorkInfoViewedStateFlow.value

    override suspend fun setDelay(newDelay: Int) {
        savedDelayList += newDelay
        delayStateFlow.value = newDelay
    }

    override fun delayFlow(): Flow<Int> = delayStateFlow

    override suspend fun setGrayForceEnabled(isEnabled: Boolean) {
        grayForceEnabledStateFlow.value = isEnabled
    }

    override fun grayForceEnabledFlow(): Flow<Boolean> = grayForceEnabledStateFlow

    override suspend fun setAlarmTriggerTime(triggerTimeMillis: Long) {
        alarmTriggerTimeStateFlow.value = triggerTimeMillis
    }

    override suspend fun clearAlarmTriggerTime() {
        alarmTriggerTimeStateFlow.value = null
    }

    override fun alarmTriggerTimeFlow(): Flow<Long?> = alarmTriggerTimeStateFlow

    override suspend fun setBackgroundWorkInfoViewed() {
        backgroundWorkInfoViewedStateFlow.value = true
    }

    override fun backgroundWorkInfoViewedFlow(): Flow<Boolean> = backgroundWorkInfoViewedStateFlow
}
