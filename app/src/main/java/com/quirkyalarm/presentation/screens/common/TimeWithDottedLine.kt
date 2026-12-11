package com.quirkyalarm.presentation.screens.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.quirkyalarm.theme.BrandColor
import com.quirkyalarm.theme.Dimens
import com.quirkyalarm.theme.Heading24BrandColor

/**
 * TimeWithDottedLine is a composable function that displays a time string with a dotted line underneath it.
 * It uses a Text composable to display the time and a Canvas to draw the dotted line.
 * The width of the dotted line matches the width of the time text.
 * @param time: The time string to display.
 */
@Composable
fun TimeWithDottedLine(time: String) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val textStyle = MaterialTheme.typography.displaySmall.copy(
        color = BrandColor,
        fontSize = 24.sp
    )

    val measuredText = textMeasurer.measure(
        text = AnnotatedString(time),
        style = textStyle
    )
    val textWidthDp = with(density) { measuredText.size.width.toDp() }

    val lineHeight = Dimens.dp6 // 🔼 Increased from dp2 to dp4 for taller dots

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Heading24BrandColor(text = time, textAlign = TextAlign.Center)

        Canvas(
            modifier = Modifier
                .width(textWidthDp)
                .height(lineHeight)
                .padding(top = Dimens.dp4)
        ) {
            val dotWidth = Dimens.dp4.toPx()
            val gap = Dimens.dp2.toPx()
            val strokeHeight = size.height // match canvas height
            var x = 0f

            while (x < size.width) {
                drawLine(
                    color = BrandColor,
                    start = Offset(x, 0f),
                    end = Offset(x + dotWidth, 0f),
                    strokeWidth = strokeHeight
                )
                x += dotWidth + gap
            }
        }
    }
}

/**
 * PreviewTimeWithDottedLine is a preview function for the TimeWithDottedLine composable.
 * It allows you to see how the TimeWithDottedLine looks in the Android Studio preview pane.
 */
@Preview(showBackground = true)
@Composable
fun PreviewTimeWithDottedLine() {
    TimeWithDottedLine(time = "8:01 PM")
}
