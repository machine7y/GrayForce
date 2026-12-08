package machine7y.grayforce.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import machine7y.grayforce.domain.model.BackgroundWorkCheck
import machine7y.grayforce.domain.model.BackgroundWorkStatus
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.domain.repository.BackgroundWorkRepository
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import org.junit.Test

class GetBackgroundWorkStatusUseCaseTest {

    private val backgroundWorkRepository = mockk<BackgroundWorkRepository>()
    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()

    @Test
    fun `invoke returns all checks with their results when vendor has own restrictions`() = runTest {
        stubChecks(vendor = DeviceVendor.HUAWEI)
        val useCase = createUseCase()

        val status = useCase()

        assertThat(status).isEqualTo(
            BackgroundWorkStatus(
                vendor = DeviceVendor.HUAWEI,
                checkMap = mapOf(
                    BackgroundWorkCheck.EXACT_ALARMS to true,
                    BackgroundWorkCheck.BACKGROUND_ACTIVITY to false,
                    BackgroundWorkCheck.BATTERY_OPTIMIZATION to true,
                ),
            ),
        )
    }

    @Test
    fun `invoke skips battery optimization check when vendor has no own restrictions`() = runTest {
        stubChecks(vendor = DeviceVendor.OTHER)
        val useCase = createUseCase()

        val status = useCase()

        assertThat(status.checkMap.keys).containsExactly(
            BackgroundWorkCheck.EXACT_ALARMS,
            BackgroundWorkCheck.BACKGROUND_ACTIVITY,
        ).inOrder()
    }

    /** The results differ from each other, so a swapped check fails the comparison. */
    private fun stubChecks(vendor: DeviceVendor) {
        every { backgroundWorkRepository.deviceVendor() } returns vendor
        every { deviceSettingsRepository.canScheduleExactAlarms() } returns true
        every { backgroundWorkRepository.isBackgroundActivityAllowed() } returns false
        every { backgroundWorkRepository.isIgnoringBatteryOptimizations() } returns true
    }

    private fun createUseCase() = GetBackgroundWorkStatusUseCase(
        backgroundWorkRepository = backgroundWorkRepository,
        deviceSettingsRepository = deviceSettingsRepository,
    )
}
