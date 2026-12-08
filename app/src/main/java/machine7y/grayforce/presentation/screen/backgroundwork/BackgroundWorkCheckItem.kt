package machine7y.grayforce.presentation.screen.backgroundwork

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import machine7y.grayforce.R
import machine7y.grayforce.core.utils.OsVersion
import machine7y.grayforce.domain.model.BackgroundWorkCheck
import machine7y.grayforce.presentation.compose.component.PrimaryButton
import machine7y.grayforce.presentation.theme.Theme
import machine7y.grayforce.presentation.theme.appColorScheme
import machine7y.grayforce.presentation.utils.openAppDetailsSettings
import machine7y.grayforce.presentation.utils.openBatteryOptimizationSettings
import machine7y.grayforce.presentation.utils.openExactAlarmSettings

@Composable
fun BackgroundWorkCheckItem(
    check: BackgroundWorkCheck,
    isPassed: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val content = check.toContent()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.text_padding)),
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Icon(
                imageVector = if (isPassed) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                tint = if (isPassed) MaterialTheme.appColorScheme.primary else MaterialTheme.colorScheme.error,
            )
            Column {
                Text(
                    text = stringResource(content.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(if (isPassed) content.passedRes else content.failedRes),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        if (!isPassed) {
            PrimaryButton(
                text = stringResource(R.string.background_work_open_settings),
                onClick = { content.openSettings(context) },
                modifier = Modifier
                    .padding(top = dimensionResource(R.dimen.text_padding)),
            )
        }
    }
}

private class CheckContent(
    @param:StringRes val titleRes: Int,
    @param:StringRes val passedRes: Int,
    @param:StringRes val failedRes: Int,
    val openSettings: (Context) -> Unit,
)

private fun BackgroundWorkCheck.toContent(): CheckContent = when (this) {
    BackgroundWorkCheck.EXACT_ALARMS -> CheckContent(
        titleRes = R.string.background_work_exact_alarms_title,
        passedRes = R.string.background_work_exact_alarms_passed,
        failedRes = R.string.background_work_exact_alarms_failed,
        // The check fails only on Android 12+, the version check is for lint.
        openSettings = { context -> if (OsVersion.atLeastS()) context.openExactAlarmSettings() },
    )
    BackgroundWorkCheck.BACKGROUND_ACTIVITY -> CheckContent(
        titleRes = R.string.background_work_background_activity_title,
        passedRes = R.string.background_work_background_activity_passed,
        failedRes = R.string.background_work_background_activity_failed,
        openSettings = { context -> context.openAppDetailsSettings() },
    )
    BackgroundWorkCheck.BATTERY_OPTIMIZATION -> CheckContent(
        titleRes = R.string.background_work_battery_optimization_title,
        passedRes = R.string.background_work_battery_optimization_passed,
        failedRes = R.string.background_work_battery_optimization_failed,
        openSettings = { context -> context.openBatteryOptimizationSettings() },
    )
}

@Preview(showBackground = true)
@Composable
private fun BackgroundWorkCheckItemPreview() {
    Theme {
        BackgroundWorkCheckItem(
            check = BackgroundWorkCheck.BATTERY_OPTIMIZATION,
            isPassed = false,
        )
    }
}
