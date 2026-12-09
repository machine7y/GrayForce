package machine7y.grayforce

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import machine7y.grayforce.core.di.ApplicationScope
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.usecase.RestoreGrayscaleAlarmUseCase
import machine7y.grayforce.presentation.tile.GrayscaleTileStateHolder

@AndroidEntryPoint
class MainTileService : TileService() {

    @Inject
    lateinit var deviceSettingsRepository: DeviceSettingsRepository

    @Inject
    lateinit var grayscaleTileStateHolder: GrayscaleTileStateHolder

    @Inject
    lateinit var restoreGrayscaleAlarmUseCase: RestoreGrayscaleAlarmUseCase

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    private val listeningScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onTileAdded() {
        deviceSettingsRepository.disableGrayscale()
    }

    override fun onStartListening() {
        // Opening the panel is a chance to catch up an alarm the system dropped. The application scope, so closing
        // the panel doesn't cancel it.
        applicationScope.launch { restoreGrayscaleAlarmUseCase() }
        listeningScope.launch {
            grayscaleTileStateHolder.tileActiveFlow().collect(::renderTile)
        }
    }

    override fun onStopListening() {
        listeningScope.coroutineContext.cancelChildren()
    }

    override fun onClick() {
        // The switch runs in the holder, so closing the panel or destroying this service doesn't cancel it.
        grayscaleTileStateHolder.onClick()
    }

    override fun onDestroy() {
        listeningScope.cancel()
        super.onDestroy()
    }

    private fun renderTile(isActive: Boolean) {
        val tile = qsTile ?: return

        tile.state = if (isActive) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
