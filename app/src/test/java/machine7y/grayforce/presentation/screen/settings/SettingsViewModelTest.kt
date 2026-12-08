package machine7y.grayforce.presentation.screen.settings

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import machine7y.grayforce.MainDispatcherRule
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.domain.repository.BackgroundWorkRepository
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.FakeSettingsRepository
import machine7y.grayforce.domain.usecase.IsBackgroundWorkAttentionNeededUseCase
import machine7y.grayforce.domain.usecase.RestoreGrayscaleAlarmUseCase
import machine7y.grayforce.domain.usecase.ScheduleGrayscaleAlarmIfNeededUseCase
import machine7y.grayforce.domain.usecase.SwitchGrayscaleUseCase
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()
    private val backgroundWorkRepository = mockk<BackgroundWorkRepository>()
    private val switchGrayscaleUseCase = mockk<SwitchGrayscaleUseCase>()
    private val scheduleGrayscaleAlarmIfNeededUseCase = mockk<ScheduleGrayscaleAlarmIfNeededUseCase>()
    private val restoreGrayscaleAlarmUseCase = mockk<RestoreGrayscaleAlarmUseCase>()
    private val isBackgroundWorkAttentionNeededUseCase = mockk<IsBackgroundWorkAttentionNeededUseCase>()

    @Test
    fun `init shows device flags, vendor and stored settings`() = runTest {
        stubDeviceFlags(hasWriteSecureSettingsPermission = true, canScheduleExactAlarms = false)
        every { backgroundWorkRepository.deviceVendor() } returns DeviceVendor.XIAOMI
        val settingsRepository = FakeSettingsRepository(delay = 120, isGrayForceEnabled = true)

        val viewModel = createSettingsViewModel(settingsRepository)

        assertThat(viewModel.state).isEqualTo(
            SettingsState(
                hasWriteSecureSettingsPermission = true,
                canScheduleExactAlarms = false,
                deviceVendor = DeviceVendor.XIAOMI,
                isGrayForceEnabled = true,
                delaySliderValue = 47f,
            ),
        )
    }

    @Test
    fun `init saves snapped delay when stored delay is off the scale grid`() = runTest {
        stubDeviceFlags()
        val settingsRepository = FakeSettingsRepository(delay = 340)

        val viewModel = createSettingsViewModel(settingsRepository)

        assertThat(viewModel.state.delaySliderValue).isEqualTo(66f)
        assertThat(settingsRepository.savedDelayList).containsExactly(330)
    }

    @Test
    fun `init does not save delay when stored delay is on the scale grid`() = runTest {
        stubDeviceFlags()
        val settingsRepository = FakeSettingsRepository(delay = 330)

        createSettingsViewModel(settingsRepository)

        assertThat(settingsRepository.savedDelayList).isEmpty()
    }

    @Test
    fun `resumed refreshes device flags`() = runTest {
        every { deviceSettingsRepository.hasWriteSecureSettingsPermission() } returnsMany listOf(false, true)
        every { deviceSettingsRepository.canScheduleExactAlarms() } returnsMany listOf(false, true)
        every { backgroundWorkRepository.deviceVendor() } returns DeviceVendor.OTHER
        stubResumeUseCases()
        val viewModel = createSettingsViewModel()

        viewModel.onEvent(SettingsEvent.Resumed)

        assertThat(viewModel.state.hasWriteSecureSettingsPermission).isTrue()
        assertThat(viewModel.state.canScheduleExactAlarms).isTrue()
    }

    @Test
    fun `resumed restores grayscale alarm`() = runTest {
        stubDeviceFlags()
        stubResumeUseCases()
        val viewModel = createSettingsViewModel()

        viewModel.onEvent(SettingsEvent.Resumed)

        coVerify(exactly = 1) { restoreGrayscaleAlarmUseCase() }
    }

    @Test
    fun `resumed shows background work attention from use case`() = runTest {
        stubDeviceFlags()
        stubResumeUseCases(isBackgroundWorkAttentionNeeded = true)
        val viewModel = createSettingsViewModel()

        viewModel.onEvent(SettingsEvent.Resumed)

        assertThat(viewModel.state.isBackgroundWorkAttentionNeeded).isTrue()
    }

    @Test
    fun `slider value change updates state without saving delay`() = runTest {
        stubDeviceFlags()
        val settingsRepository = FakeSettingsRepository(delay = 120)
        val viewModel = createSettingsViewModel(settingsRepository)

        viewModel.onEvent(SettingsEvent.DelaySliderValueChanged(value = 10.4f))

        assertThat(viewModel.state.delaySliderValue).isEqualTo(10.4f)
        assertThat(settingsRepository.savedDelayList).isEmpty()
    }

    @Test
    fun `slider value change finished saves seconds of nearest slider position`() = runTest {
        stubDeviceFlags()
        val settingsRepository = FakeSettingsRepository(delay = 120)
        val viewModel = createSettingsViewModel(settingsRepository)
        viewModel.onEvent(SettingsEvent.DelaySliderValueChanged(value = 65.6f))

        viewModel.onEvent(SettingsEvent.DelaySliderValueChangeFinished)

        assertThat(settingsRepository.savedDelayList).containsExactly(330)
    }

    @Test
    fun `increase click moves slider one position up and saves delay`() = runTest {
        stubDeviceFlags()
        val settingsRepository = FakeSettingsRepository(delay = 120)
        val viewModel = createSettingsViewModel(settingsRepository)

        viewModel.onEvent(SettingsEvent.DelayIncreaseClicked)

        assertThat(viewModel.state.delaySliderValue).isEqualTo(48f)
        assertThat(settingsRepository.savedDelayList).containsExactly(130)
    }

    @Test
    fun `increase click keeps slider at last position when delay is maximum`() = runTest {
        stubDeviceFlags()
        val settingsRepository = FakeSettingsRepository(delay = 10_800)
        val viewModel = createSettingsViewModel(settingsRepository)

        viewModel.onEvent(SettingsEvent.DelayIncreaseClicked)

        assertThat(viewModel.state.delaySliderValue).isEqualTo(149f)
        assertThat(settingsRepository.savedDelayList).containsExactly(10_800)
    }

    @Test
    fun `decrease click moves slider one position down and saves delay`() = runTest {
        stubDeviceFlags()
        val settingsRepository = FakeSettingsRepository(delay = 120)
        val viewModel = createSettingsViewModel(settingsRepository)

        viewModel.onEvent(SettingsEvent.DelayDecreaseClicked)

        assertThat(viewModel.state.delaySliderValue).isEqualTo(46f)
        assertThat(settingsRepository.savedDelayList).containsExactly(115)
    }

    @Test
    fun `decrease click keeps slider at first position when delay is minimum`() = runTest {
        stubDeviceFlags()
        val settingsRepository = FakeSettingsRepository(delay = 1)
        val viewModel = createSettingsViewModel(settingsRepository)

        viewModel.onEvent(SettingsEvent.DelayDecreaseClicked)

        assertThat(viewModel.state.delaySliderValue).isEqualTo(0f)
        assertThat(settingsRepository.savedDelayList).containsExactly(1)
    }

    @Test
    fun `GrayForce checked change saves setting before launching alarm`() = runTest {
        stubDeviceFlags()
        val settingsRepository = FakeSettingsRepository(isGrayForceEnabled = false)
        var isGrayForceEnabledOnAlarmLaunch: Boolean? = null
        coEvery { scheduleGrayscaleAlarmIfNeededUseCase() } answers {
            isGrayForceEnabledOnAlarmLaunch = settingsRepository.isGrayForceEnabled
        }
        val viewModel = createSettingsViewModel(settingsRepository)

        viewModel.onEvent(SettingsEvent.GrayForceCheckedChanged(isChecked = true))

        assertThat(isGrayForceEnabledOnAlarmLaunch).isTrue()
        assertThat(viewModel.state.isGrayForceEnabled).isTrue()
    }

    @Test
    fun `switch grayscale click switches grayscale`() = runTest {
        stubDeviceFlags()
        coJustRun { switchGrayscaleUseCase() }
        val viewModel = createSettingsViewModel()

        viewModel.onEvent(SettingsEvent.SwitchGrayscaleClicked)

        coVerify(exactly = 1) { switchGrayscaleUseCase() }
    }

    private fun stubResumeUseCases(isBackgroundWorkAttentionNeeded: Boolean = false) {
        coJustRun { restoreGrayscaleAlarmUseCase() }
        coEvery { isBackgroundWorkAttentionNeededUseCase() } returns isBackgroundWorkAttentionNeeded
    }

    private fun stubDeviceFlags(
        hasWriteSecureSettingsPermission: Boolean = true,
        canScheduleExactAlarms: Boolean = true,
    ) {
        every { deviceSettingsRepository.hasWriteSecureSettingsPermission() } returns hasWriteSecureSettingsPermission
        every { deviceSettingsRepository.canScheduleExactAlarms() } returns canScheduleExactAlarms
        every { backgroundWorkRepository.deviceVendor() } returns DeviceVendor.OTHER
    }

    private fun createSettingsViewModel(
        settingsRepository: FakeSettingsRepository = FakeSettingsRepository(),
    ) = SettingsViewModel(
        deviceSettingsRepository = deviceSettingsRepository,
        settingsRepository = settingsRepository,
        switchGrayscaleUseCase = switchGrayscaleUseCase,
        scheduleGrayscaleAlarmIfNeededUseCase = scheduleGrayscaleAlarmIfNeededUseCase,
        restoreGrayscaleAlarmUseCase = restoreGrayscaleAlarmUseCase,
        isBackgroundWorkAttentionNeededUseCase = isBackgroundWorkAttentionNeededUseCase,
        backgroundWorkRepository = backgroundWorkRepository,
    )
}
