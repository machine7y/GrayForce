package machine7y.grayforce.presentation.compose.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import machine7y.grayforce.R
import machine7y.grayforce.presentation.compose.modifier.bottomShadow
import machine7y.grayforce.presentation.theme.Theme
import machine7y.grayforce.presentation.theme.appColorScheme

@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    action: @Composable () -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .bottomShadow(
                height = dimensionResource(R.dimen.top_bar_shadow_height),
                color = MaterialTheme.appColorScheme.shadow,
            )
            .height(TopAppBarDefaults.TopAppBarExpandedHeight)
            .padding(horizontal = dimensionResource(R.dimen.top_bar_padding_horizontal)),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart),
        ) {
            navigationIcon()
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = dimensionResource(R.dimen.top_bar_title_padding_horizontal)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd),
        ) {
            action()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppTopBarPreview() {
    Theme {
        AppTopBar(
            title = "GrayForce",
        )
    }
}
