package machine7y.grayforce

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.GrayscaleSwitchRepository
import javax.inject.Inject

@AndroidEntryPoint
class MainTileService : TileService() {

    @Inject
    lateinit var deviceSettingsRepository: DeviceSettingsRepository
    @Inject
    lateinit var grayscaleSwitchRepository: GrayscaleSwitchRepository

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onTileAdded() {
        deviceSettingsRepository.disableGrayscale()
        updateTile()
    }

    override fun onStartListening() {
        updateTile()
    }

    override fun onClick() {
        if (!deviceSettingsRepository.hasWriteSecureSettingsPermission()) {
            updateTile()
            return
        }

        coroutineScope.launch {
            grayscaleSwitchRepository.switchGrayscale()
        }
        forceUpdateTile()
    }

    override fun onDestroy() {
        coroutineScope.cancel()
        super.onDestroy()
    }

    private fun updateTile() {
        val hasWriteSecureSettingsPermission = deviceSettingsRepository.hasWriteSecureSettingsPermission()
        val isGrayscaleEnabled = deviceSettingsRepository.isGrayscaleEnabled()

        qsTile.state = if (hasWriteSecureSettingsPermission && isGrayscaleEnabled) {
            Tile.STATE_ACTIVE
        } else {
            Tile.STATE_INACTIVE
        }
        qsTile.updateTile()
    }

    private fun forceUpdateTile() {
        qsTile.state = if (qsTile.state == Tile.STATE_INACTIVE) {
            Tile.STATE_ACTIVE
        } else {
            Tile.STATE_INACTIVE
        }
        qsTile.updateTile()
    }
}
