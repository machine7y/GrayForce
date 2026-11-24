package machine7y.grayforce.presentation.screen.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.core.net.toUri
import machine7y.grayforce.R
import machine7y.grayforce.core.utils.OsVersion
import machine7y.grayforce.presentation.theme.Theme
import machine7y.grayforce.presentation.theme.appColorScheme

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
        Button(
            onClick = {
                // The warning is shown only on Android 12+, the check is for lint. The package URI opens
                // the app's own toggle instead of the list of all apps.
                if (OsVersion.atLeastS()) {
                    val intent = Intent(
                        /* action = */ Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        /* uri = */ "package:${context.packageName}".toUri(),
                    )
                    context.startActivity(intent)
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.appColorScheme.primary,
                contentColor = MaterialTheme.appColorScheme.secondary,
            ),
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.text_padding)),
        ) {
            Text(text = stringResource(R.string.settings_exact_alarm_allow))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExactAlarmPermissionWarningPreview() {
    Theme {
        ExactAlarmPermissionWarning()
    }
}
