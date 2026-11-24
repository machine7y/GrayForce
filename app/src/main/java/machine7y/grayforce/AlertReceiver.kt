package machine7y.grayforce

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.GrayscaleSwitchRepository
import machine7y.grayforce.domain.repository.SettingsRepository
import javax.inject.Inject

@AndroidEntryPoint
class AlertReceiver : BroadcastReceiver() {

    @Inject
    lateinit var deviceSettingsRepository: DeviceSettingsRepository
    @Inject
    lateinit var settingsRepository: SettingsRepository
    @Inject
    lateinit var grayscaleSwitchRepository: GrayscaleSwitchRepository

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()

        coroutineScope.launch {
            try {
                if (deviceSettingsRepository.isGrayscaleEnabled()) return@launch
                if (!settingsRepository.grayForceEnabledFlow().first()) return@launch

                grayscaleSwitchRepository.switchGrayscale()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
