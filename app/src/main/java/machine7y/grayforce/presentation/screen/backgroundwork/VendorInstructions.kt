package machine7y.grayforce.presentation.screen.backgroundwork

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import machine7y.grayforce.R
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.presentation.compose.component.PrimaryButton
import machine7y.grayforce.presentation.theme.Theme
import machine7y.grayforce.presentation.utils.openAppDetailsSettings

@Composable
fun VendorInstructions(
    vendor: DeviceVendor,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val content = vendor.toContent()

    Column(
        modifier = modifier,
    ) {
        Text(
            text = stringResource(content.titleRes),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(content.stepsRes),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.text_padding)),
        )
        if (vendor.hasOwnBackgroundRestrictions) {
            PrimaryButton(
                text = stringResource(R.string.background_work_open_app_info),
                onClick = { context.openAppDetailsSettings() },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = dimensionResource(R.dimen.text_padding)),
            )
            Text(
                text = stringResource(R.string.background_work_vendor_names_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(top = dimensionResource(R.dimen.text_padding)),
            )
        }
    }
}

private class VendorContent(
    @param:StringRes val titleRes: Int,
    @param:StringRes val stepsRes: Int,
)

private fun DeviceVendor.toContent(): VendorContent = when (this) {
    DeviceVendor.HUAWEI -> VendorContent(
        titleRes = R.string.background_work_title_huawei,
        stepsRes = R.string.background_work_steps_huawei,
    )
    DeviceVendor.XIAOMI -> VendorContent(
        titleRes = R.string.background_work_title_xiaomi,
        stepsRes = R.string.background_work_steps_xiaomi,
    )
    DeviceVendor.SAMSUNG -> VendorContent(
        titleRes = R.string.background_work_title_samsung,
        stepsRes = R.string.background_work_steps_samsung,
    )
    DeviceVendor.OPPO -> VendorContent(
        titleRes = R.string.background_work_title_oppo,
        stepsRes = R.string.background_work_steps_oppo,
    )
    DeviceVendor.VIVO -> VendorContent(
        titleRes = R.string.background_work_title_vivo,
        stepsRes = R.string.background_work_steps_vivo,
    )
    DeviceVendor.OTHER -> VendorContent(
        titleRes = R.string.background_work_title_other,
        stepsRes = R.string.background_work_steps_other,
    )
}

@Preview(showBackground = true)
@Composable
private fun VendorInstructionsPreview() {
    Theme {
        VendorInstructions(
            vendor = DeviceVendor.HUAWEI,
        )
    }
}
