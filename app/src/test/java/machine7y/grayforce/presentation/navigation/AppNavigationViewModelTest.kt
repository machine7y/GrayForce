package machine7y.grayforce.presentation.navigation

import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import org.junit.Test

class AppNavigationViewModelTest {

    private val deviceSettingsRepository = mockk<DeviceSettingsRepository>()

    @Test
    fun `rootRoute returns installation when permission is not granted`() {
        every { deviceSettingsRepository.hasWriteSecureSettingsPermission() } returns false
        val viewModel = AppNavigationViewModel(deviceSettingsRepository)

        assertThat(viewModel.rootRoute()).isEqualTo(InstallationRoute)
    }

    @Test
    fun `rootRoute returns settings when permission is granted`() {
        every { deviceSettingsRepository.hasWriteSecureSettingsPermission() } returns true
        val viewModel = AppNavigationViewModel(deviceSettingsRepository)

        assertThat(viewModel.rootRoute()).isEqualTo(SettingsRoute)
    }
}
