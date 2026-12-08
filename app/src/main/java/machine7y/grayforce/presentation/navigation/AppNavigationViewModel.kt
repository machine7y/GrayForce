package machine7y.grayforce.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import dagger.hilt.android.lifecycle.HiltViewModel
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import javax.inject.Inject

@HiltViewModel
class AppNavigationViewModel @Inject constructor(
    private val deviceSettingsRepository: DeviceSettingsRepository,
) : ViewModel() {

    /** The screen at the bottom of the back stack: setup until the app has its permission, then settings. */
    fun rootRoute(): NavKey =
        if (deviceSettingsRepository.hasWriteSecureSettingsPermission()) SettingsRoute else InstallationRoute
}
