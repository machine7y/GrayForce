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

class ScheduleGrayscaleAlarmIfNeededUseCaseTest {

    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()
    private val alarmScheduler = mockk<AlarmScheduler>()

    @Test
    fun `invoke stores and schedules alarm after delay from now when grayscale is off and GrayForce is on`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val settingsRepository = FakeSettingsRepository(delay = 45, isGrayForceEnabled = true)
        val useCase = createUseCase(settingsRepository)

        useCase()

        assertThat(settingsRepository.alarmTriggerTimeMillis).isEqualTo(NOW_MILLIS + 45_000L)
        verify(exactly = 1) { alarmScheduler.scheduleAlarm(NOW_MILLIS + 45_000L) }
        verify(exactly = 0) { deviceSettingsRepository.toggleGrayscale() }
    }

    @Test
    fun `invoke does nothing when grayscale is already on`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val useCase = createUseCase(FakeSettingsRepository(isGrayForceEnabled = true))

        useCase()

        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    @Test
    fun `invoke does nothing when GrayForce is off`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val useCase = createUseCase(FakeSettingsRepository(isGrayForceEnabled = false))

        useCase()

        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    private fun stubDevice(isGrayscaleEnabled: Boolean) {
        every { deviceSettingsRepository.isGrayscaleEnabled() } returns isGrayscaleEnabled
        justRun { deviceSettingsRepository.toggleGrayscale() }
        justRun { alarmScheduler.scheduleAlarm(any()) }
    }

    private fun createUseCase(settingsRepository: FakeSettingsRepository) = ScheduleGrayscaleAlarmIfNeededUseCase(
        shouldForceGrayscaleUseCase = ShouldForceGrayscaleUseCase(
            settingsRepository = settingsRepository,
            deviceSettingsRepository = deviceSettingsRepository,
        ),
        scheduleGrayscaleAlarmUseCase = ScheduleGrayscaleAlarmUseCase(
            settingsRepository = settingsRepository,
            alarmScheduler = alarmScheduler,
            clock = createFixedClock(),
        ),
    )
}
