package machine7y.grayforce.presentation.compose.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import kotlinx.coroutines.launch
import machine7y.grayforce.R

private val linkStyles = TextLinkStyles(
    style = SpanStyle(
        textDecoration = TextDecoration.Underline,
    ),
)
private val copyableTextStyles = TextLinkStyles(
    style = SpanStyle(
        fontFamily = FontFamily.Monospace,
        textDecoration = TextDecoration.Underline,
    ),
)

/**
 * Text where every occurrence of [linkList] opens in a browser
 * and every occurrence of [copyableTextList] is passed to [onCopyableTextClicked].
 */
@Composable
fun ClickableText(
    text: String,
    modifier: Modifier = Modifier,
    linkList: List<String> = emptyList(),
    copyableTextList: List<String> = emptyList(),
    onCopyableTextClicked: suspend (String) -> Unit = {},
    textAlign: TextAlign = TextAlign.Start,
) {
    val scope = rememberCoroutineScope()
    val linkPartList = linkList.map { link ->
        ClickablePart(
            text = link,
            annotation = LinkAnnotation.Url(
                url = link,
                styles = linkStyles,
            ),
        )
    }
    val copyablePartList = copyableTextList.map { copyableText ->
        ClickablePart(
            text = copyableText,
            annotation = LinkAnnotation.Clickable(
                tag = copyableText,
                styles = copyableTextStyles,
                linkInteractionListener = { scope.launch { onCopyableTextClicked(copyableText) } },
            ),
        )
    }
    val annotatedText = buildAnnotatedString {
        var position = 0

        text.findClickableRangeList(linkPartList + copyablePartList).forEach { clickableRange ->
            append(text.substring(position, clickableRange.range.first))
            withLink(clickableRange.annotation) { append(text.substring(clickableRange.range)) }
            position = clickableRange.range.last + 1
        }
        append(text.substring(position))
    }

    Text(
        text = annotatedText,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = textAlign,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .padding(dimensionResource(R.dimen.text_padding)),
    )
}

private data class ClickablePart(
    val text: String,
    val annotation: LinkAnnotation,
)

private data class ClickableRange(
    val range: IntRange,
    val annotation: LinkAnnotation,
)

/**
 * Longer parts win on overlap: otherwise "./adb devices" inside "sudo ./adb devices"
 * would make the tap copy the command without "sudo".
 */
private fun String.findClickableRangeList(partList: List<ClickablePart>): List<ClickableRange> {
    val clickableRangeList = mutableListOf<ClickableRange>()

    partList
        .filter { part -> part.text.isNotEmpty() }
        .sortedByDescending { part -> part.text.length }
        .forEach { part ->
            findOccurrenceRangeList(part.text)
                .filter { range -> clickableRangeList.none { it.range.overlaps(range) } }
                .forEach { range ->
                    clickableRangeList += ClickableRange(
                        range = range,
                        annotation = part.annotation,
                    )
                }
        }

    return clickableRangeList.sortedBy { it.range.first }
}

private fun String.findOccurrenceRangeList(part: String): List<IntRange> =
    generateSequence(indexOf(part)) { start -> indexOf(part, start + part.length) }
        .takeWhile { start -> start >= 0 }
        .map { start -> start until start + part.length }
        .toList()

private fun IntRange.overlaps(other: IntRange): Boolean = first <= other.last && other.first <= last
