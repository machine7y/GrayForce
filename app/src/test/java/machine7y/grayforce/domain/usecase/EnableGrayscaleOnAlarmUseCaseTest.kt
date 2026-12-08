package machine7y.grayforce.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.FakeSettingsRepository
import org.junit.Test

private const val TRIGGER_TIME_MILLIS = 1_000L

class EnableGrayscaleOnAlarmUseCaseTest {

    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()

    @Test
    fun `invoke enables grayscale and clears trigger time when grayscale is off and GrayForce is on`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val settingsRepository = createSettingsRepository(isGrayForceEnabled = true)
        val useCase = createUseCase(settingsRepository)

        val isEnabled = useCase()

        assertThat(isEnabled).isTrue()
        verify(exactly = 1) { deviceSettingsRepository.enableGrayscale() }
        assertThat(settingsRepository.alarmTriggerTimeMillis).isNull()
    }

    @Test
    fun `invoke clears trigger time without enabling when grayscale is already on`() = runTest {
        stubDevice(isGrayscaleEnabled = true)
        val settingsRepository = createSettingsRepository(isGrayForceEnabled = true)
        val useCase = createUseCase(settingsRepository)

        val isEnabled = useCase()

        assertThat(isEnabled).isFalse()
        verify(exactly = 0) { deviceSettingsRepository.enableGrayscale() }
        assertThat(settingsRepository.alarmTriggerTimeMillis).isNull()
    }

    @Test
    fun `invoke clears trigger time without enabling when GrayForce is off`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val settingsRepository = createSettingsRepository(isGrayForceEnabled = false)
        val useCase = createUseCase(settingsRepository)

        val isEnabled = useCase()

        assertThat(isEnabled).isFalse()
        verify(exactly = 0) { deviceSettingsRepository.enableGrayscale() }
        assertThat(settingsRepository.alarmTriggerTimeMillis).isNull()
    }

    @Test
    fun `invoke keeps trigger time when enabling grayscale fails`() = runTest {
        stubDevice(isGrayscaleEnabled = false)
        val exception = SecurityException()
        every { deviceSettingsRepository.enableGrayscale() } throws exception
        val settingsRepository = createSettingsRepository(isGrayForceEnabled = true)
        val useCase = createUseCase(settingsRepository)

        val thrown = runCatching { useCase() }.exceptionOrNull()

        assertThat(thrown).isSameInstanceAs(exception)
        assertThat(settingsRepository.alarmTriggerTimeMillis).isEqualTo(TRIGGER_TIME_MILLIS)
    }

    private fun stubDevice(isGrayscaleEnabled: Boolean) {
        every { deviceSettingsRepository.isGrayscaleEnabled() } returns isGrayscaleEnabled
        justRun { deviceSettingsRepository.enableGrayscale() }
    }

    private fun createSettingsRepository(isGrayForceEnabled: Boolean) = FakeSettingsRepository(
        isGrayForceEnabled = isGrayForceEnabled,
        alarmTriggerTimeMillis = TRIGGER_TIME_MILLIS,
    )

    private fun createUseCase(settingsRepository: FakeSettingsRepository) = EnableGrayscaleOnAlarmUseCase(
        shouldForceGrayscaleUseCase = ShouldForceGrayscaleUseCase(
            settingsRepository = settingsRepository,
            deviceSettingsRepository = deviceSettingsRepository,
        ),
        deviceSettingsRepository = deviceSettingsRepository,
        settingsRepository = settingsRepository,
    )
}
