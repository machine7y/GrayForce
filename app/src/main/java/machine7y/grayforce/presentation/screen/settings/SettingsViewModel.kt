package machine7y.grayforce.presentation.screen.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import machine7y.grayforce.data.DeviceSettingsRepository
import machine7y.grayforce.data.GrayscaleSwitchRepository
import machine7y.grayforce.data.SettingsRepository
import machine7y.grayforce.delayRange
import machine7y.grayforce.presentation.base.mvvm.BaseViewModel
import machine7y.grayforce.presentation.utils.scaleValue
import machine7y.grayforce.presentation.utils.unscaleValue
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
                updateUiState { copy(delaySliderValue = delay.unscaleValue().toFloat()) }
            }
        }
    }

    override fun onEvent(event: SettingsEvent) {
        when (event) {
            SettingsEvent.Resumed -> updateUiState {
                copy(hasWriteSecureSettingsPermission = deviceSettingsRepository.hasWriteSecureSettingsPermission())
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
        updateUiState { copy(delaySliderValue = (delaySliderValue + step).coerceIn(delayRange)) }
        saveDelay()
    }

    private fun saveDelay() {
        val delay = state.delaySliderValue.toInt().scaleValue()
        launch { settingsRepository.setDelay(delay) }
    }

    private fun setGrayForceEnabled(isEnabled: Boolean) {
        launch {
            settingsRepository.setGrayForceEnable(isEnabled)
            grayscaleSwitchRepository.launchAlarmIfNeeded()
        }
    }
}
