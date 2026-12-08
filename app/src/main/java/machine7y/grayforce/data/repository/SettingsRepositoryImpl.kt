package machine7y.grayforce.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import machine7y.grayforce.domain.DEFAULT_DELAY
import machine7y.grayforce.domain.DEFAULT_GRAY_FORCE_ENABLED
import machine7y.grayforce.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

private const val STORE_NAME = "settings"

private val delayKey = intPreferencesKey("delay_key")
private val grayForceEnabledKey = booleanPreferencesKey("gray_force_enabled_key")
private val alarmTriggerTimeKey = longPreferencesKey("alarm_trigger_time_key")
private val backgroundWorkInfoViewedKey = booleanPreferencesKey("background_work_info_viewed_key")

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SettingsRepository {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = STORE_NAME)

    override suspend fun setDelay(newDelay: Int) {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[delayKey] = newDelay
            }
        }
    }

    override fun delayFlow(): Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[delayKey] ?: DEFAULT_DELAY
    }

    override suspend fun setGrayForceEnabled(isEnabled: Boolean) {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[grayForceEnabledKey] = isEnabled
            }
        }
    }

    override fun grayForceEnabledFlow(): Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[grayForceEnabledKey] ?: DEFAULT_GRAY_FORCE_ENABLED
    }

    override suspend fun setAlarmTriggerTime(triggerTimeMillis: Long) {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[alarmTriggerTimeKey] = triggerTimeMillis
            }
        }
    }

    override suspend fun clearAlarmTriggerTime() {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences.remove(alarmTriggerTimeKey)
            }
        }
    }

    override fun alarmTriggerTimeFlow(): Flow<Long?> = context.dataStore.data.map { preferences ->
        preferences[alarmTriggerTimeKey]
    }

    override suspend fun setBackgroundWorkInfoViewed() {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[backgroundWorkInfoViewedKey] = true
            }
        }
    }

    override fun backgroundWorkInfoViewedFlow(): Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[backgroundWorkInfoViewedKey] ?: false
    }
}
