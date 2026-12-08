package machine7y.grayforce.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import machine7y.grayforce.presentation.screen.backgroundwork.BackgroundWorkScreen
import machine7y.grayforce.presentation.screen.settings.SettingsScreen

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(SettingsRoute)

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
            entry<SettingsRoute> {
                SettingsScreen(onBackgroundWorkInfoClick = { backStack.add(BackgroundWorkRoute) })
            }
            entry<BackgroundWorkRoute> {
                BackgroundWorkScreen(onBackClick = { backStack.removeLastOrNull() })
            }
        },
    )
}
