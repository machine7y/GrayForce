package machine7y.grayforce.presentation.screen.backgroundwork

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import machine7y.grayforce.R
import machine7y.grayforce.domain.model.BackgroundWorkCheck
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.presentation.compose.component.AppTopBar
import machine7y.grayforce.presentation.compose.effect.OnResumeEffect
import machine7y.grayforce.presentation.theme.Theme

@Composable
fun BackgroundWorkScreen(
    onBackClick: () -> Unit,
    viewModel: BackgroundWorkViewModel = hiltViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    OnResumeEffect {
        viewModel.onEvent(BackgroundWorkEvent.Resumed)
    }
    BackgroundWorkScreenContent(
        state = state,
        onBackClick = onBackClick,
    )
}

@Composable
private fun BackgroundWorkScreenContent(
    state: BackgroundWorkState,
    onBackClick: () -> Unit,
) {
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
                title = stringResource(R.string.background_work_title),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.background_work_item_spacing)),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = dimensionResource(R.dimen.content_padding_horizontal),
                        vertical = dimensionResource(R.dimen.content_padding_vertical),
                    ),
            ) {
                Text(
                    text = stringResource(R.string.background_work_intro),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                state.checkMap.forEach { (check, isPassed) ->
                    BackgroundWorkCheckItem(
                        check = check,
                        isPassed = isPassed,
                        modifier = Modifier
                            .fillMaxWidth(),
                    )
                }
                VendorInstructions(
                    vendor = state.vendor,
                    modifier = Modifier
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BackgroundWorkScreenPreview() {
    Theme {
        BackgroundWorkScreenContent(
            state = BackgroundWorkState(
                vendor = DeviceVendor.HUAWEI,
                checkMap = mapOf(
                    BackgroundWorkCheck.EXACT_ALARMS to true,
                    BackgroundWorkCheck.BACKGROUND_ACTIVITY to true,
                    BackgroundWorkCheck.BATTERY_OPTIMIZATION to false,
                ),
            ),
            onBackClick = {},
        )
    }
}
