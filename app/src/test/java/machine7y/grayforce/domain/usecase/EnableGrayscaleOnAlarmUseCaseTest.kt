package machine7y.grayforce.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.FakeSettingsRepository
import machine7y.grayforce.domain.scheduler.AlarmScheduler
import org.junit.Test

class EnableGrayscaleOnAlarmUseCaseTest {

    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()
    private val alarmScheduler = mockk<AlarmScheduler>()

    @Test
    fun `invoke toggles grayscale without new alarm when grayscale is off and GrayForce is on`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val useCase = createUseCase(FakeSettingsRepository(isGrayForceEnabled = true))

        val isEnabled = useCase()

        assertThat(isEnabled).isTrue()
        verify(exactly = 1) { deviceSettingsRepository.toggleGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    @Test
    fun `invoke returns false without toggling when grayscale is already on`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val useCase = createUseCase(FakeSettingsRepository(isGrayForceEnabled = true))

        val isEnabled = useCase()

        assertThat(isEnabled).isFalse()
        verify(exactly = 0) { deviceSettingsRepository.toggleGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    @Test
    fun `invoke returns false without toggling when GrayForce is off`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val useCase = createUseCase(FakeSettingsRepository(isGrayForceEnabled = false))

        val isEnabled = useCase()

        assertThat(isEnabled).isFalse()
        verify(exactly = 0) { deviceSettingsRepository.toggleGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    private fun stubDevice(isGrayscaleEnabled: Boolean) {
        every { deviceSettingsRepository.isGrayscaleEnabled() } returns isGrayscaleEnabled
        justRun { deviceSettingsRepository.toggleGrayscale() }
        justRun { alarmScheduler.scheduleAlarm(any()) }
    }

    private fun createUseCase(settingsRepository: FakeSettingsRepository): EnableGrayscaleOnAlarmUseCase {
        val scheduleGrayscaleAlarmUseCase = ScheduleGrayscaleAlarmUseCase(
            settingsRepository = settingsRepository,
            alarmScheduler = alarmScheduler,
        )
        return EnableGrayscaleOnAlarmUseCase(
            shouldForceGrayscaleUseCase = ShouldForceGrayscaleUseCase(
                settingsRepository = settingsRepository,
                deviceSettingsRepository = deviceSettingsRepository,
            ),
            switchGrayscaleUseCase = SwitchGrayscaleUseCase(
                settingsRepository = settingsRepository,
                deviceSettingsRepository = deviceSettingsRepository,
                scheduleGrayscaleAlarmUseCase = scheduleGrayscaleAlarmUseCase,
            ),
        )
    }
}
