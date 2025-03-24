package com.quirkyalarm.presentation.screens.alarm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.quirkyalarm.R
import com.quirkyalarm.theme.BrandColor
import com.quirkyalarm.theme.WhiteColor

@Composable
fun AlarmTimeBlock() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        color = WhiteColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ng_clock),
                contentDescription = "Alarm Icon",
                modifier = Modifier.size(56.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(16.dp))

            TimeWithDottedLine("8:01 PM")
        }
    }
}

@Composable
fun TimeWithDottedLine(time: String) {
    val textMeasurer = rememberTextMeasurer()
    val measuredText = textMeasurer.measure(
        text = AnnotatedString(time),
        style = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp
        )
    )

    val textWidthDp = with(LocalDensity.current) { measuredText.size.width.toDp() }

    Column {
        Text(
            text = time,
            style = MaterialTheme.typography.headlineSmall.copy(
                color = BrandColor,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
        )

        Canvas(
            modifier = Modifier
                .width(textWidthDp)
                .height(2.dp)
                .padding(top = 4.dp)
        ) {
            val dotWidth = 8.dp.toPx()
            val gap = 4.dp.toPx()
            var x = 0f

            while (x < size.width) {
                drawLine(
                    color = BrandColor,
                    start = Offset(x, 0f),
                    end = Offset(x + dotWidth, 0f),
                    strokeWidth = 2.dp.toPx()
                )
                x += dotWidth + gap
            }
        }
    }
}
