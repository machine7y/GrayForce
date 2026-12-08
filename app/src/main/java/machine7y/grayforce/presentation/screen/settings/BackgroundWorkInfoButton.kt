package machine7y.grayforce.presentation.screen.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import machine7y.grayforce.R
import machine7y.grayforce.presentation.theme.Theme

@Composable
fun BackgroundWorkInfoButton(
    isAttentionNeeded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        BadgedBox(
            badge = {
                if (isAttentionNeeded) Badge()
            },
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = stringResource(R.string.settings_background_work_info),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BackgroundWorkInfoButtonPreview() {
    Theme {
        BackgroundWorkInfoButton(
            isAttentionNeeded = true,
            onClick = {},
        )
    }
}
