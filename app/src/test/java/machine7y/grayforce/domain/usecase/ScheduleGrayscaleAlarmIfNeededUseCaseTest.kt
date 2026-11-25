package machine7y.grayforce.domain.usecase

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
    fun `invoke schedules alarm with delay in millis when grayscale is off and GrayForce is on`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val useCase = createUseCase(FakeSettingsRepository(delay = 45, isGrayForceEnabled = true))

        useCase()

        verify(exactly = 1) { alarmScheduler.scheduleAlarm(45_000L) }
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
        ),
    )
}
