package machine7y.grayforce.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import machine7y.grayforce.presentation.compose.effect.OnResumeEffect
import machine7y.grayforce.presentation.screen.backgroundwork.BackgroundWorkScreen
import machine7y.grayforce.presentation.screen.installation.InstallationScreen
import machine7y.grayforce.presentation.screen.settings.SettingsScreen

@Composable
fun AppNavigation(viewModel: AppNavigationViewModel = hiltViewModel()) {
    val backStack = rememberNavBackStack(viewModel.rootRoute())

    // The permission is granted from a computer while the app is open, and can be revoked the same way. A restored
    // back stack may also be stale. So on every resume the root follows the permission, and the stack is replaced
    // instead of pushed onto, so Back doesn't return to the other root.
    OnResumeEffect {
        val rootRoute = viewModel.rootRoute()
        if (backStack.firstOrNull() != rootRoute) {
            backStack.clear()
            backStack.add(rootRoute)
        }
    }
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        // The view model decorator scopes each screen's view model to its entry, so it's cleared when the screen
        // leaves the back stack.
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<InstallationRoute> {
                InstallationScreen()
            }
            entry<SettingsRoute> {
                SettingsScreen(onBackgroundWorkInfoClick = { backStack.add(BackgroundWorkRoute) })
            }
            entry<BackgroundWorkRoute> {
                BackgroundWorkScreen(onBackClick = { backStack.removeLastOrNull() })
            }
        },
    )
}
