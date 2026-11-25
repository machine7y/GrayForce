package machine7y.grayforce

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.usecase.SwitchGrayscaleUseCase
import javax.inject.Inject

@AndroidEntryPoint
class MainTileService : TileService() {

    @Inject
    lateinit var deviceSettingsRepository: DeviceSettingsRepository
    @Inject
    lateinit var switchGrayscaleUseCase: SwitchGrayscaleUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // Separate scope, so onStopListening cancels only the subscription and not a switch in progress.
    private val listeningScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val switchMutex = Mutex()

    override fun onTileAdded() {
        deviceSettingsRepository.disableGrayscale()
    }

    override fun onStartListening() {
        listeningScope.launch {
            deviceSettingsRepository.grayscaleEnabledFlow().collect(::renderTile)
        }
    }

    override fun onStopListening() {
        listeningScope.coroutineContext.cancelChildren()
    }

    override fun onClick() {
        // The tile isn't updated here: the grayscale flow renders it once the setting has actually changed.
        // onClick runs on the main thread, so tryLock drops a second tap while a switch is in progress.
        if (!deviceSettingsRepository.hasWriteSecureSettingsPermission() || !switchMutex.tryLock()) return

        serviceScope.launch {
            try {
                switchGrayscaleUseCase()
            } finally {
                switchMutex.unlock()
            }
        }
    }

    override fun onDestroy() {
        listeningScope.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun renderTile(isGrayscaleEnabled: Boolean) {
        val tile = qsTile ?: return

        tile.state = if (deviceSettingsRepository.hasWriteSecureSettingsPermission() && isGrayscaleEnabled) {
            Tile.STATE_ACTIVE
        } else {
            Tile.STATE_INACTIVE
        }
        tile.updateTile()
    }
}
