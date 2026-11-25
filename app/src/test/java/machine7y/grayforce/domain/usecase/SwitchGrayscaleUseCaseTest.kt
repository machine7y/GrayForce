package machine7y.grayforce.domain.usecase

import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.test.runTest
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.FakeSettingsRepository
import machine7y.grayforce.domain.scheduler.AlarmScheduler
import org.junit.Test

class SwitchGrayscaleUseCaseTest {

    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()
    private val alarmScheduler = mockk<AlarmScheduler>()

    @Test
    fun `invoke schedules alarm before toggling when grayscale and GrayForce are enabled`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val useCase = createUseCase(FakeSettingsRepository(delay = 90, isGrayForceEnabled = true))

        useCase()

        verifyOrder {
            alarmScheduler.scheduleAlarm(90_000L)
            deviceSettingsRepository.toggleGrayscale()
        }
    }

    @Test
    fun `invoke toggles without alarm when grayscale is disabled`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val useCase = createUseCase(FakeSettingsRepository(isGrayForceEnabled = true))

        useCase()

        verify(exactly = 1) { deviceSettingsRepository.toggleGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    @Test
    fun `invoke toggles without alarm when GrayForce is disabled`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val useCase = createUseCase(FakeSettingsRepository(isGrayForceEnabled = false))

        useCase()

        verify(exactly = 1) { deviceSettingsRepository.toggleGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    private fun stubDevice(isGrayscaleEnabled: Boolean) {
        every { deviceSettingsRepository.isGrayscaleEnabled() } returns isGrayscaleEnabled
        justRun { deviceSettingsRepository.toggleGrayscale() }
        justRun { alarmScheduler.scheduleAlarm(any()) }
    }

    private fun createUseCase(settingsRepository: FakeSettingsRepository) = SwitchGrayscaleUseCase(
        settingsRepository = settingsRepository,
        deviceSettingsRepository = deviceSettingsRepository,
        scheduleGrayscaleAlarmUseCase = ScheduleGrayscaleAlarmUseCase(
            settingsRepository = settingsRepository,
            alarmScheduler = alarmScheduler,
        ),
    )
}
