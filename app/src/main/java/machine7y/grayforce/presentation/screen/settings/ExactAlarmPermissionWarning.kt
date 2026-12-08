package machine7y.grayforce.presentation.screen.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import machine7y.grayforce.R
import machine7y.grayforce.core.utils.OsVersion
import machine7y.grayforce.presentation.compose.component.PrimaryButton
import machine7y.grayforce.presentation.theme.Theme
import machine7y.grayforce.presentation.theme.appColorScheme
import machine7y.grayforce.presentation.utils.openExactAlarmSettings

@Composable
fun ExactAlarmPermissionWarning(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(dimensionResource(R.dimen.warning_corner_radius))

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .border(
                width = dimensionResource(R.dimen.warning_border_width),
                color = MaterialTheme.appColorScheme.primary,
                shape = shape,
            )
            .padding(dimensionResource(R.dimen.warning_padding)),
    ) {
        Text(
            text = stringResource(R.string.settings_exact_alarm_warning),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        PrimaryButton(
            text = stringResource(R.string.settings_exact_alarm_allow),
            onClick = {
                // The warning is shown only on Android 12+, the check is for lint.
                if (OsVersion.atLeastS()) context.openExactAlarmSettings()
            },
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.text_padding)),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExactAlarmPermissionWarningPreview() {
    Theme {
        ExactAlarmPermissionWarning()
    }
}
