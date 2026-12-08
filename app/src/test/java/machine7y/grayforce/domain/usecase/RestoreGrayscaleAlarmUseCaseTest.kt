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

class RestoreGrayscaleAlarmUseCaseTest {

    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()
    private val alarmScheduler = mockk<AlarmScheduler>()

    @Test
    fun `invoke does nothing when no alarm is pending`() = runTest {
        val useCase = createUseCase(createSettingsRepository(alarmTriggerTimeMillis = null))

        useCase()

        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
        verify(exactly = 0) { deviceSettingsRepository.enableGrayscale() }
    }

    @Test
    fun `invoke enables grayscale and clears trigger time without new alarm when trigger time is now`() = runTest {
        stubDevice()
        val settingsRepository = createSettingsRepository(alarmTriggerTimeMillis = NOW_MILLIS)
        val useCase = createUseCase(settingsRepository)

        useCase()

        verify(exactly = 1) { deviceSettingsRepository.enableGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
        assertThat(settingsRepository.alarmTriggerTimeMillis).isNull()
    }

    @Test
    fun `invoke schedules alarm again for stored time when trigger time is one milli ahead`() = runTest {
        stubDevice()
        val settingsRepository = createSettingsRepository(alarmTriggerTimeMillis = NOW_MILLIS + 1)
        val useCase = createUseCase(settingsRepository)

        useCase()

        verify(exactly = 1) { alarmScheduler.scheduleAlarm(NOW_MILLIS + 1) }
        verify(exactly = 0) { deviceSettingsRepository.enableGrayscale() }
        assertThat(settingsRepository.alarmTriggerTimeMillis).isEqualTo(NOW_MILLIS + 1)
    }

    private fun stubDevice() {
        every { deviceSettingsRepository.isGrayscaleEnabled() } returns false
        justRun { deviceSettingsRepository.enableGrayscale() }
        justRun { alarmScheduler.scheduleAlarm(any()) }
    }

    private fun createSettingsRepository(alarmTriggerTimeMillis: Long?) = FakeSettingsRepository(
        isGrayForceEnabled = true,
        alarmTriggerTimeMillis = alarmTriggerTimeMillis,
    )

    private fun createUseCase(settingsRepository: FakeSettingsRepository) = RestoreGrayscaleAlarmUseCase(
        settingsRepository = settingsRepository,
        alarmScheduler = alarmScheduler,
        enableGrayscaleOnAlarmUseCase = EnableGrayscaleOnAlarmUseCase(
            shouldForceGrayscaleUseCase = ShouldForceGrayscaleUseCase(
                settingsRepository = settingsRepository,
                deviceSettingsRepository = deviceSettingsRepository,
            ),
            deviceSettingsRepository = deviceSettingsRepository,
            settingsRepository = settingsRepository,
        ),
        clock = createFixedClock(),
    )
}
