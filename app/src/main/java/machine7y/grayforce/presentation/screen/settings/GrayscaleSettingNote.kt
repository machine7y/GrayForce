package machine7y.grayforce.presentation.screen.settings

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import machine7y.grayforce.R
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.presentation.theme.Theme

/** Grayscale is a phone setting, so it outlives the app: tells where the user can find it without GrayForce. */
@Composable
fun GrayscaleSettingNote(
    vendor: DeviceVendor,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.settings_grayscale_setting_note, stringResource(vendor.settingPathRes())),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.secondary,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}

@StringRes
private fun DeviceVendor.settingPathRes(): Int = when (this) {
    DeviceVendor.HUAWEI -> R.string.settings_grayscale_setting_path_huawei
    DeviceVendor.XIAOMI -> R.string.settings_grayscale_setting_path_xiaomi
    DeviceVendor.SAMSUNG -> R.string.settings_grayscale_setting_path_samsung
    DeviceVendor.OPPO -> R.string.settings_grayscale_setting_path_oppo
    DeviceVendor.VIVO -> R.string.settings_grayscale_setting_path_vivo
    DeviceVendor.OTHER -> R.string.settings_grayscale_setting_path_other
}

@Preview(showBackground = true)
@Composable
private fun GrayscaleSettingNotePreview() {
    Theme {
        GrayscaleSettingNote(
            vendor = DeviceVendor.HUAWEI,
        )
    }
}
