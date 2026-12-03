package machine7y.grayforce.presentation.tile

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import machine7y.grayforce.core.di.ApplicationScope
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.usecase.SwitchGrayscaleUseCase
import javax.inject.Inject
import javax.inject.Singleton

/**
 * State of the quick settings tile. A tap shows the target state at once, because the switch itself is slow. When the
 * switch ends, the real setting decides what the tile shows: the target state on success, the old one after a failure.
 *
 * A singleton, so a switch in progress and its target state survive the tile service being unbound or destroyed.
 */
@Singleton
class GrayscaleTileStateHolder @Inject constructor(
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val switchGrayscaleUseCase: SwitchGrayscaleUseCase,
    @param:ApplicationScope private val applicationScope: CoroutineScope,
) {

    private val switchStateFlow = MutableStateFlow(TileSwitchState())
    private val switchMutex = Mutex()

    /** Whether the tile is shown active. Observes the grayscale setting while collected. */
    fun tileActiveFlow(): Flow<Boolean> = channelFlow {
        // The setting may have changed while nobody observed it: refresh it before the first value is sent.
        updateGrayscaleEnabled(deviceSettingsRepository.isGrayscaleEnabled())
        launch { deviceSettingsRepository.grayscaleEnabledFlow().collect(::updateGrayscaleEnabled) }

        switchStateFlow.collect { state ->
            send(deviceSettingsRepository.hasWriteSecureSettingsPermission() && state.shownGrayscaleEnabled)
        }
    }
        .distinctUntilChanged()

    /** Shows the opposite state at once and switches grayscale. A tap while a switch is in progress is ignored. */
    fun onClick() {
        if (!deviceSettingsRepository.hasWriteSecureSettingsPermission() || !switchMutex.tryLock()) return

        // The target comes from the real setting, because the use case toggles that and not what the tile shows.
        val isGrayscaleEnabled = deviceSettingsRepository.isGrayscaleEnabled()
        switchStateFlow.update {
            it.copy(
                isGrayscaleEnabled = isGrayscaleEnabled,
                isSwitching = true,
                targetGrayscaleEnabled = !isGrayscaleEnabled,
            )
        }
        applicationScope.launch {
            try {
                switchGrayscaleUseCase()
            } catch (_: TimeoutCancellationException) {
                // A timeout is a failed switch, not a cancellation of this coroutine.
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                // Nothing to do here: finally shows the real setting, which rolls the tile back.
            } finally {
                // Read directly instead of waiting for the observer: its onChange arrives a moment after the write,
                // and showing its stale value until then would flash the old state.
                switchStateFlow.update {
                    it.copy(isGrayscaleEnabled = deviceSettingsRepository.isGrayscaleEnabled(), isSwitching = false)
                }
                switchMutex.unlock()
            }
        }
    }

    private fun updateGrayscaleEnabled(isEnabled: Boolean) {
        switchStateFlow.update { it.copy(isGrayscaleEnabled = isEnabled) }
    }
}

/** [isGrayscaleEnabled] is the last known real setting; [targetGrayscaleEnabled] is shown while [isSwitching]. */
private data class TileSwitchState(
    val isGrayscaleEnabled: Boolean = false,
    val isSwitching: Boolean = false,
    val targetGrayscaleEnabled: Boolean = false,
) {

    val shownGrayscaleEnabled: Boolean
        get() = if (isSwitching) targetGrayscaleEnabled else isGrayscaleEnabled
}
