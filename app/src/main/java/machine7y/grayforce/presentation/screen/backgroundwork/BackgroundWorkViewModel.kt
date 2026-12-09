package machine7y.grayforce.presentation.screen.backgroundwork

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import machine7y.grayforce.domain.repository.SettingsRepository
import machine7y.grayforce.domain.usecase.GetBackgroundWorkStatusUseCase
import machine7y.grayforce.presentation.base.mvvm.BaseViewModel

@HiltViewModel
class BackgroundWorkViewModel @Inject constructor(
    private val getBackgroundWorkStatusUseCase: GetBackgroundWorkStatusUseCase,
    private val settingsRepository: SettingsRepository,
) : BaseViewModel<BackgroundWorkState, BackgroundWorkInternalState, BackgroundWorkEvent, BackgroundWorkLabel>(
    initialState = BackgroundWorkState(),
    initialInternalState = BackgroundWorkInternalState,
) {

    init {
        launch { settingsRepository.setBackgroundWorkInfoViewed() }
    }

    override fun onEvent(event: BackgroundWorkEvent) {
        when (event) {
            // The user may come back from the system settings with a check fixed.
            BackgroundWorkEvent.Resumed -> refreshStatus()
        }
    }

    private fun refreshStatus() {
        launch {
            val status = getBackgroundWorkStatusUseCase()
            updateUiState {
                copy(
                    vendor = status.vendor,
                    checkMap = status.checkMap,
                )
            }
        }
    }
}
