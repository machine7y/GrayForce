package machine7y.grayforce.presentation.screen.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import machine7y.grayforce.R
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.presentation.compose.component.AppTopBar
import machine7y.grayforce.presentation.compose.component.ClickableText
import machine7y.grayforce.presentation.compose.component.DebouncedIconButton
import machine7y.grayforce.presentation.compose.effect.OnResumeEffect
import machine7y.grayforce.presentation.theme.Theme
import machine7y.grayforce.presentation.theme.appColorScheme
import machine7y.grayforce.presentation.utils.DelayScale
import machine7y.grayforce.presentation.utils.copyToClipboard
import machine7y.grayforce.presentation.utils.toDurationString

@Composable
fun SettingsScreen(
    onBackgroundWorkInfoClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    OnResumeEffect {
        viewModel.onEvent(SettingsEvent.Resumed)
    }
    SettingsScreenContent(
        state = state,
        onEvent = viewModel::onEvent,
        onBackgroundWorkInfoClick = onBackgroundWorkInfoClick,
    )
}

@Composable
private fun SettingsScreenContent(
    state: SettingsState,
    onEvent: (SettingsEvent) -> Unit,
    onBackgroundWorkInfoClick: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard: Clipboard = LocalClipboard.current
    val githubLink = stringResource(R.string.github_link)
    val copiedMessageFormat = stringResource(R.string.copied_format)

    val onCommandClicked: suspend (String) -> Unit = {
        val message = String.format(copiedMessageFormat, it)
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        clipboard.copyToClipboard(it)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            AppTopBar(
                title = stringResource(R.string.app_name),
                action = {
                    BackgroundWorkInfoButton(
                        isAttentionNeeded = state.isBackgroundWorkAttentionNeeded,
                        onClick = onBackgroundWorkInfoClick,
                    )
                },
            )
            if (state.hasWriteSecureSettingsPermission) {
                Settings(
                    state = state,
                    onEvent = onEvent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(
                            horizontal = dimensionResource(R.dimen.content_padding_horizontal),
                            vertical = dimensionResource(R.dimen.content_padding_vertical),
                        ),
                )
            } else {
                InstallationInstructions(
                    onCommandClicked = onCommandClicked,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = dimensionResource(R.dimen.content_padding_horizontal))
                        .verticalScroll(rememberScrollState()),
                )
            }
            ClickableText(
                text = githubLink,
                linkList = listOf(githubLink),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Settings(
    state: SettingsState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    BoxWithConstraints(
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight),
        ) {
            if (!state.canScheduleExactAlarms) {
                ExactAlarmPermissionWarning(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = dimensionResource(R.dimen.title_spacing_bottom)),
                )
            }
            Text(
                text = stringResource(R.string.setup_countdown_timer),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth(),
            )
            Spacer(
                modifier = Modifier
                    .height(dimensionResource(R.dimen.title_spacing_bottom)),
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    val incDecTint = if (state.isGrayForceEnabled) {
                        MaterialTheme.appColorScheme.disabled
                    } else {
                        MaterialTheme.appColorScheme.secondary
                    }
                    val incDecBackground = if (state.isGrayForceEnabled) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.appColorScheme.primary
                    }

                    DebouncedIconButton(
                        onClick = { onEvent(SettingsEvent.DelayDecreaseClicked) },
                        enabled = !state.isGrayForceEnabled,
                        modifier = Modifier
                            .background(
                                color = incDecBackground,
                                shape = CircleShape,
                            )
                            .size(dimensionResource(R.dimen.round_icon_button_size_small)),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = null,
                            tint = incDecTint,
                        )
                    }
                    Text(
                        text = state.delaySeconds.toDurationString(context),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f),
                    )
                    DebouncedIconButton(
                        onClick = { onEvent(SettingsEvent.DelayIncreaseClicked) },
                        enabled = !state.isGrayForceEnabled,
                        modifier = Modifier
                            .background(
                                color = incDecBackground,
                                shape = CircleShape,
                            )
                            .size(dimensionResource(R.dimen.round_icon_button_size_small)),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = incDecTint,
                        )
                    }
                }

                Slider(
                    value = state.delaySliderValue,
                    onValueChange = { onEvent(SettingsEvent.DelaySliderValueChanged(it)) },
                    onValueChangeFinished = { onEvent(SettingsEvent.DelaySliderValueChangeFinished) },
                    valueRange = DelayScale.sliderValueRange,
                    steps = DelayScale.sliderSteps,
                    enabled = !state.isGrayForceEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.appColorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.surface,
                        inactiveTrackColor = MaterialTheme.colorScheme.surface,
                        inactiveTickColor = MaterialTheme.appColorScheme.primary,
                        activeTickColor = MaterialTheme.appColorScheme.primary,
                        disabledThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledActiveTrackColor = MaterialTheme.colorScheme.surface,
                        disabledInactiveTrackColor = MaterialTheme.colorScheme.surface,
                        disabledInactiveTickColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledActiveTickColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                Spacer(
                    modifier = Modifier
                        .height(dimensionResource(R.dimen.switch_spacing_top)),
                )
                Switch(
                    checked = state.isGrayForceEnabled,
                    onCheckedChange = { onEvent(SettingsEvent.GrayForceCheckedChanged(it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.surface,
                        checkedTrackColor = MaterialTheme.appColorScheme.primary,
                        uncheckedThumbColor = MaterialTheme.appColorScheme.primary,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surface,
                        uncheckedBorderColor = MaterialTheme.appColorScheme.primary,
                        checkedBorderColor = MaterialTheme.appColorScheme.primary,
                    ),
                )
                GrayscaleSettingNote(
                    vendor = state.deviceVendor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimensionResource(R.dimen.grayscale_setting_note_padding_horizontal),
                            top = dimensionResource(R.dimen.switch_spacing_top),
                            end = dimensionResource(R.dimen.grayscale_setting_note_padding_horizontal),
                        ),
                )
            }
            Spacer(
                modifier = Modifier
                    .weight(1f),
            )
            IconButton(
                onClick = { onEvent(SettingsEvent.SwitchGrayscaleClicked) },
                modifier = Modifier
                    .background(
                        color = MaterialTheme.appColorScheme.primary,
                        shape = CircleShape,
                    )
                    .align(Alignment.CenterHorizontally),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_circle_arrows),
                    contentDescription = null,
                    tint = MaterialTheme.appColorScheme.secondary,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    Theme {
        SettingsScreenContent(
            state = SettingsState(
                hasWriteSecureSettingsPermission = true,
                canScheduleExactAlarms = false,
                deviceVendor = DeviceVendor.HUAWEI,
            ),
            onEvent = {},
            onBackgroundWorkInfoClick = {},
        )
    }
}
