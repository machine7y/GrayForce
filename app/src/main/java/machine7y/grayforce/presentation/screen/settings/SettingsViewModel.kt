package machine7y.grayforce.presentation.screen.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.GrayscaleSwitchRepository
import machine7y.grayforce.domain.repository.SettingsRepository
import machine7y.grayforce.presentation.base.mvvm.BaseViewModel
import machine7y.grayforce.presentation.utils.DelayScale
import javax.inject.Inject

private const val DELAY_BUTTON_STEP = 1f

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val settingsRepository: SettingsRepository,
    private val grayscaleSwitchRepository: GrayscaleSwitchRepository,
) : BaseViewModel<SettingsState, SettingsInternalState, SettingsEvent, SettingsLabel>(
    initialState = SettingsState(
        hasWriteSecureSettingsPermission = deviceSettingsRepository.hasWriteSecureSettingsPermission(),
        canScheduleExactAlarms = deviceSettingsRepository.canScheduleExactAlarms(),
    ),
    initialInternalState = SettingsInternalState,
) {

    init {
        launch {
            settingsRepository.grayForceEnabledFlow().collect { isEnabled ->
                updateUiState { copy(isGrayForceEnabled = isEnabled) }
            }
        }
        launch {
            settingsRepository.delayFlow().collect { delay ->
                val index = DelayScale.toIndex(delay)
                updateUiState { copy(delaySliderValue = index.toFloat()) }
                // A delay saved with an older scale may be off the grid or above its maximum: store the value
                // the slider shows, otherwise the alarm would fire after a different delay.
                val snappedDelay = DelayScale.toSeconds(index)
                if (snappedDelay != delay) settingsRepository.setDelay(snappedDelay)
            }
        }
    }

    override fun onEvent(event: SettingsEvent) {
        when (event) {
            SettingsEvent.Resumed -> updateUiState {
                copy(
                    hasWriteSecureSettingsPermission = deviceSettingsRepository.hasWriteSecureSettingsPermission(),
                    canScheduleExactAlarms = deviceSettingsRepository.canScheduleExactAlarms(),
                )
            }
            is SettingsEvent.DelaySliderValueChanged -> updateUiState { copy(delaySliderValue = event.value) }
            SettingsEvent.DelaySliderValueChangeFinished -> saveDelay()
            SettingsEvent.DelayDecreaseClicked -> changeDelayBy(-DELAY_BUTTON_STEP)
            SettingsEvent.DelayIncreaseClicked -> changeDelayBy(DELAY_BUTTON_STEP)
            is SettingsEvent.GrayForceCheckedChanged -> setGrayForceEnabled(event.isChecked)
            SettingsEvent.SwitchGrayscaleClicked -> launch { grayscaleSwitchRepository.switchGrayscale() }
        }
    }

    private fun changeDelayBy(step: Float) {
        updateUiState { copy(delaySliderValue = (delaySliderValue + step).coerceIn(DelayScale.sliderValueRange)) }
        saveDelay()
    }

    private fun saveDelay() {
        val delay = state.delaySeconds
        launch { settingsRepository.setDelay(delay) }
    }

    private fun setGrayForceEnabled(isEnabled: Boolean) {
        launch {
            settingsRepository.setGrayForceEnabled(isEnabled)
            grayscaleSwitchRepository.launchAlarmIfNeeded()
        }
    }
}
