package machine7y.grayforce.presentation.screen.backgroundwork

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import machine7y.grayforce.MainDispatcherRule
import machine7y.grayforce.domain.model.BackgroundWorkCheck
import machine7y.grayforce.domain.model.BackgroundWorkStatus
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.domain.repository.FakeSettingsRepository
import machine7y.grayforce.domain.usecase.GetBackgroundWorkStatusUseCase
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BackgroundWorkViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getBackgroundWorkStatusUseCase = mockk<GetBackgroundWorkStatusUseCase>()

    @Test
    fun `init marks background work info as viewed`() = runTest {
        val settingsRepository = FakeSettingsRepository(isBackgroundWorkInfoViewed = false)

        createBackgroundWorkViewModel(settingsRepository)

        assertThat(settingsRepository.isBackgroundWorkInfoViewed).isTrue()
    }

    @Test
    fun `resumed shows vendor and checks of current status`() = runTest {
        val checkMap = mapOf(
            BackgroundWorkCheck.EXACT_ALARMS to true,
            BackgroundWorkCheck.BATTERY_OPTIMIZATION to false,
        )
        coEvery { getBackgroundWorkStatusUseCase() } returns BackgroundWorkStatus(
            vendor = DeviceVendor.XIAOMI,
            checkMap = checkMap,
        )
        val viewModel = createBackgroundWorkViewModel()

        viewModel.onEvent(BackgroundWorkEvent.Resumed)

        assertThat(viewModel.state).isEqualTo(
            BackgroundWorkState(
                vendor = DeviceVendor.XIAOMI,
                checkMap = checkMap,
            ),
        )
    }

    private fun createBackgroundWorkViewModel(settingsRepository: FakeSettingsRepository = FakeSettingsRepository()) =
        BackgroundWorkViewModel(
            getBackgroundWorkStatusUseCase = getBackgroundWorkStatusUseCase,
            settingsRepository = settingsRepository,
        )
}
