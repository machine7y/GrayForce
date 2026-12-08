package machine7y.grayforce.presentation.screen.installation

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import machine7y.grayforce.R
import machine7y.grayforce.presentation.compose.component.AppTopBar
import machine7y.grayforce.presentation.compose.component.ClickableText
import machine7y.grayforce.presentation.theme.Theme
import machine7y.grayforce.presentation.utils.copyToClipboard

@Composable
fun InstallationScreen() {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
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
            )
            InstallationInstructions(
                onCommandClicked = onCommandClicked,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = dimensionResource(R.dimen.content_padding_horizontal))
                    .verticalScroll(rememberScrollState()),
            )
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

@Preview(showBackground = true)
@Composable
private fun InstallationScreenPreview() {
    Theme {
        InstallationScreen()
    }
}
