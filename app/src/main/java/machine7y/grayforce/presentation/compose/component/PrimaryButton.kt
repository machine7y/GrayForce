package machine7y.grayforce.presentation.compose.component

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import machine7y.grayforce.presentation.theme.Theme
import machine7y.grayforce.presentation.theme.appColorScheme

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.appColorScheme.primary,
            contentColor = MaterialTheme.appColorScheme.secondary,
        ),
        modifier = modifier,
    ) {
        Text(text = text)
    }
}

@Preview(showBackground = true)
@Composable
private fun PrimaryButtonPreview() {
    Theme {
        PrimaryButton(
            text = "Allow",
            onClick = {},
        )
    }
}
