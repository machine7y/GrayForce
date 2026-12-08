package machine7y.grayforce.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import machine7y.grayforce.domain.model.BackgroundWorkStatus
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.domain.repository.FakeSettingsRepository
import org.junit.Test

class IsBackgroundWorkAttentionNeededUseCaseTest {

    private val getBackgroundWorkStatusUseCase = mockk<GetBackgroundWorkStatusUseCase>()

    @Test
    fun `invoke returns true when vendor has own restrictions and info is not viewed`() = runTest {
        stubStatus(vendor = DeviceVendor.HUAWEI)
        val useCase = createUseCase(FakeSettingsRepository(isBackgroundWorkInfoViewed = false))

        assertThat(useCase()).isTrue()
    }

    @Test
    fun `invoke returns false when vendor has own restrictions and info is viewed`() = runTest {
        stubStatus(vendor = DeviceVendor.HUAWEI)
        val useCase = createUseCase(FakeSettingsRepository(isBackgroundWorkInfoViewed = true))

        assertThat(useCase()).isFalse()
    }

    private fun stubStatus(vendor: DeviceVendor) {
        coEvery { getBackgroundWorkStatusUseCase() } returns BackgroundWorkStatus(
            vendor = vendor,
            checkMap = emptyMap(),
        )
    }

    private fun createUseCase(settingsRepository: FakeSettingsRepository) = IsBackgroundWorkAttentionNeededUseCase(
        getBackgroundWorkStatusUseCase = getBackgroundWorkStatusUseCase,
        settingsRepository = settingsRepository,
    )
}
