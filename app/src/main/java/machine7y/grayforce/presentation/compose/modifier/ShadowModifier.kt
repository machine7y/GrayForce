package machine7y.grayforce.presentation.compose.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

fun Modifier.bottomShadow(
    height: Dp,
    color: Color,
) = this.drawBehind {
    val heightPx = height.toPx()
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(color, Color.Transparent),
            startY = size.height,
            endY = size.height + heightPx,
        ),
        topLeft = Offset(0f, size.height),
        size = Size(size.width, heightPx),
    )
}
