package machine7y.grayforce.presentation.screen.installation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import machine7y.grayforce.R
import machine7y.grayforce.presentation.compose.component.ClickableText
import machine7y.grayforce.presentation.theme.Theme

@Composable
fun InstallationInstructions(
    onCommandClicked: suspend (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedDesktopOs by rememberSaveable { mutableStateOf(DesktopOs.WINDOWS) }
    val githubLink = stringResource(R.string.github_link)

    Column(
        modifier = modifier,
    ) {
        ClickableText(
            text = stringResource(R.string.instructions_intro),
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.scrollable_text_padding_vertical)),
        )
        InstructionsTitle(R.string.instructions_safety_title)
        ClickableText(
            text = stringResource(R.string.instructions_safety_body, githubLink),
            linkList = listOf(githubLink),
        )
        InstructionsTitle(R.string.instructions_phone_title)
        ClickableText(
            text = stringResource(R.string.instructions_phone_body),
        )
        InstructionsTitle(R.string.instructions_computer_title)
        SecondaryTabRow(
            selectedTabIndex = selectedDesktopOs.ordinal,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.tab_row_padding_top)),
        ) {
            DesktopOs.entries.forEach { desktopOs ->
                Tab(
                    selected = desktopOs == selectedDesktopOs,
                    onClick = { selectedDesktopOs = desktopOs },
                    text = { Text(stringResource(desktopOs.titleRes)) },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        DesktopOsInstructions(
            desktopOs = selectedDesktopOs,
            onCommandClicked = onCommandClicked,
        )
        InstructionsTitle(R.string.instructions_done_title)
        ClickableText(
            text = stringResource(R.string.instructions_done_body),
        )
        InstructionsTitle(R.string.instructions_problems_title)
        ClickableText(
            text = stringResource(R.string.instructions_problems_body),
            modifier = Modifier
                .padding(bottom = dimensionResource(R.dimen.scrollable_text_padding_vertical)),
        )
    }
}

@Composable
private fun InstructionsTitle(@StringRes textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(
                start = dimensionResource(R.dimen.section_title_padding_horizontal),
                top = dimensionResource(R.dimen.section_title_padding_top),
                end = dimensionResource(R.dimen.section_title_padding_horizontal),
            ),
    )
}

@Composable
private fun DesktopOsInstructions(
    desktopOs: DesktopOs,
    onCommandClicked: suspend (String) -> Unit,
) {
    val pageLink = stringResource(R.string.platform_tools_page_link)
    val downloadLink = stringResource(desktopOs.downloadLinkRes)
    val commandList = desktopOs.commandResList.map { commandRes -> stringResource(commandRes) }

    ClickableText(
        text = stringResource(desktopOs.instructionsRes, pageLink, downloadLink, *commandList.toTypedArray()),
        linkList = listOf(pageLink, downloadLink),
        copyableTextList = commandList,
        onCopyableTextClicked = onCommandClicked,
    )
}

/**
 * [instructionsRes] takes the Platform-Tools page link as %1$s, the direct download link as %2$s
 * and then [commandResList] in the same order, starting from %3$s.
 */
private enum class DesktopOs(
    @param:StringRes val titleRes: Int,
    @param:StringRes val instructionsRes: Int,
    @param:StringRes val downloadLinkRes: Int,
    val commandResList: List<Int>,
) {
    WINDOWS(
        titleRes = R.string.desktop_os_windows,
        instructionsRes = R.string.instructions_windows_body,
        downloadLinkRes = R.string.platform_tools_windows_link,
        commandResList = listOf(
            R.string.command_windows_adb_devices,
            R.string.command_windows_grant,
        ),
    ),
    MACOS(
        titleRes = R.string.desktop_os_macos,
        instructionsRes = R.string.instructions_macos_body,
        downloadLinkRes = R.string.platform_tools_macos_link,
        commandResList = listOf(
            R.string.command_macos_open_folder,
            R.string.command_unix_adb_devices,
            R.string.command_unix_grant,
        ),
    ),
    LINUX(
        titleRes = R.string.desktop_os_linux,
        instructionsRes = R.string.instructions_linux_body,
        downloadLinkRes = R.string.platform_tools_linux_link,
        commandResList = listOf(
            R.string.command_linux_open_downloads,
            R.string.command_linux_unzip,
            R.string.command_linux_open_folder,
            R.string.command_unix_adb_devices,
            R.string.command_linux_sudo_kill_server,
            R.string.command_linux_sudo_adb_devices,
            R.string.command_unix_grant,
        ),
    ),
}

@Preview(showBackground = true)
@Composable
private fun InstallationInstructionsPreview() {
    Theme {
        InstallationInstructions(
            onCommandClicked = {},
        )
    }
}
