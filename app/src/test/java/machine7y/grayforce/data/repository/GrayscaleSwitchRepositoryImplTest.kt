package machine7y.grayforce.data.repository

import com.google.common.truth.Truth.assertThat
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

class GrayscaleSwitchRepositoryImplTest {

    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()
    private val alarmScheduler = mockk<AlarmScheduler>()

    @Test
    fun `switchGrayscale schedules alarm before toggling when grayscale and GrayForce are enabled`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val repository = createRepository(FakeSettingsRepository(delay = 90, isGrayForceEnabled = true))

        repository.switchGrayscale()

        verifyOrder {
            alarmScheduler.scheduleAlarm(90_000L)
            deviceSettingsRepository.toggleGrayscale()
        }
    }

    @Test
    fun `switchGrayscale toggles without alarm when grayscale is disabled`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val repository = createRepository(FakeSettingsRepository(isGrayForceEnabled = true))

        repository.switchGrayscale()

        verify(exactly = 1) { deviceSettingsRepository.toggleGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    @Test
    fun `switchGrayscale toggles without alarm when GrayForce is disabled`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val repository = createRepository(FakeSettingsRepository(isGrayForceEnabled = false))

        repository.switchGrayscale()

        verify(exactly = 1) { deviceSettingsRepository.toggleGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    @Test
    fun `launchAlarmIfNeeded schedules alarm with delay in millis when grayscale is off and GrayForce is on`() =
        runTest {
            stubDevice(isGrayscaleEnabled = false)
            val repository = createRepository(FakeSettingsRepository(delay = 45, isGrayForceEnabled = true))

            repository.launchAlarmIfNeeded()

            verify(exactly = 1) { alarmScheduler.scheduleAlarm(45_000L) }
            verify(exactly = 0) { deviceSettingsRepository.toggleGrayscale() }
        }

    @Test
    fun `launchAlarmIfNeeded does nothing when grayscale is already on`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val repository = createRepository(FakeSettingsRepository(isGrayForceEnabled = true))

        repository.launchAlarmIfNeeded()

        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    @Test
    fun `launchAlarmIfNeeded does nothing when GrayForce is off`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val repository = createRepository(FakeSettingsRepository(isGrayForceEnabled = false))

        repository.launchAlarmIfNeeded()

        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    @Test
    fun `enableGrayscaleOnAlarm toggles grayscale without new alarm when grayscale is off and GrayForce is on`() =
        runTest {
            stubDevice(isGrayscaleEnabled = false)
            val repository = createRepository(FakeSettingsRepository(isGrayForceEnabled = true))

            val isEnabled = repository.enableGrayscaleOnAlarm()

            assertThat(isEnabled).isTrue()
            verify(exactly = 1) { deviceSettingsRepository.toggleGrayscale() }
            verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
        }

    @Test
    fun `enableGrayscaleOnAlarm returns false without toggling when grayscale is already on`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val repository = createRepository(FakeSettingsRepository(isGrayForceEnabled = true))

        val isEnabled = repository.enableGrayscaleOnAlarm()

        assertThat(isEnabled).isFalse()
        verify(exactly = 0) { deviceSettingsRepository.toggleGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    @Test
    fun `enableGrayscaleOnAlarm returns false without toggling when GrayForce is off`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val repository = createRepository(FakeSettingsRepository(isGrayForceEnabled = false))

        val isEnabled = repository.enableGrayscaleOnAlarm()

        assertThat(isEnabled).isFalse()
        verify(exactly = 0) { deviceSettingsRepository.toggleGrayscale() }
        verify(exactly = 0) { alarmScheduler.scheduleAlarm(any()) }
    }

    private fun stubDevice(isGrayscaleEnabled: Boolean) {
        every { deviceSettingsRepository.isGrayscaleEnabled() } returns isGrayscaleEnabled
        justRun { deviceSettingsRepository.toggleGrayscale() }
        justRun { alarmScheduler.scheduleAlarm(any()) }
    }

    private fun createRepository(settingsRepository: FakeSettingsRepository) = GrayscaleSwitchRepositoryImpl(
        settingsRepository = settingsRepository,
        deviceSettingsRepository = deviceSettingsRepository,
        alarmScheduler = alarmScheduler,
    )
}
