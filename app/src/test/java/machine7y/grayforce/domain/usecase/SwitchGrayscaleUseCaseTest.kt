package machine7y.grayforce.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.FakeSettingsRepository
import machine7y.grayforce.domain.repository.SettingsRepository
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
            alarmScheduler.scheduleAlarm(NOW_MILLIS + 90_000L)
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

    @Test
    fun `invoke toggles when GrayForce setting loads just before the timeout`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val useCase = createUseCase(createSlowSettingsRepository(loadMillis = 2_999L))

        useCase()

        verify(exactly = 1) { deviceSettingsRepository.toggleGrayscale() }
    }

    @Test
    fun `invoke throws timeout without toggling when GrayForce setting loads at the timeout`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val useCase = createUseCase(createSlowSettingsRepository(loadMillis = 3_000L))

        val exception = runCatching { useCase() }.exceptionOrNull()

        assertThat(exception).isInstanceOf(TimeoutCancellationException::class.java)
        verify(exactly = 0) { deviceSettingsRepository.toggleGrayscale() }
    }

    private fun stubDevice(isGrayscaleEnabled: Boolean) {
        every { deviceSettingsRepository.isGrayscaleEnabled() } returns isGrayscaleEnabled
        justRun { deviceSettingsRepository.toggleGrayscale() }
        justRun { alarmScheduler.scheduleAlarm(any()) }
    }

    /** GrayForce is off, so no alarm is scheduled: the slow read is the only suspension point. */
    private fun createSlowSettingsRepository(loadMillis: Long) = mockk<SettingsRepository> {
        every { grayForceEnabledFlow() } returns flow {
            delay(loadMillis)
            emit(false)
        }
    }

    private fun createUseCase(settingsRepository: SettingsRepository) = SwitchGrayscaleUseCase(
        settingsRepository = settingsRepository,
        deviceSettingsRepository = deviceSettingsRepository,
        scheduleGrayscaleAlarmUseCase = ScheduleGrayscaleAlarmUseCase(
            settingsRepository = settingsRepository,
            alarmScheduler = alarmScheduler,
            clock = createFixedClock(),
        ),
    )
}
