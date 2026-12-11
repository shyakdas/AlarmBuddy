package com.quirkyalarm.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

@Composable
fun Heading1(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.displayLarge,
        modifier = modifier
    )
}

@Composable
fun Heading2(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.displayMedium,
        modifier = modifier
    )
}

@Composable
fun Heading3(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.displaySmall,
        modifier = modifier
    )
}

@Composable
fun Heading20Grey(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.displaySmall.copy(
            fontSize = 20.sp,
            color = Grey03Color
        ),
        modifier = modifier,
        textAlign = textAlign
    )
}

@Composable
fun Heading12Grey(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.displaySmall.copy(
            fontSize = 12.sp,
            color = Grey03Color
        ),
        modifier = modifier,
        textAlign = textAlign
    )
}

@Composable
fun Heading24BrandColor(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.displaySmall.copy(
            color = BrandColor,
            fontSize = 24.sp
        ),
        modifier = modifier,
        textAlign = textAlign
    )
}

@Composable
fun Heading24BlackColor(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.displaySmall.copy(
            color = BlackColor,
            fontSize = 24.sp
        ),
        modifier = modifier,
        textAlign = textAlign
    )
}

@Composable
fun BodyLarge(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier
    )
}

@Composable
fun BodyMedium(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}

@Composable
fun BodyMedium20White(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 20.sp,
            color = WhiteColor
        ),
        modifier = modifier
    )
}

@Composable
fun BodyMedium16BrandColor(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 16.sp,
            color = BrandColor
        ),
        modifier = modifier,
        textAlign = textAlign
    )
}

@Composable
fun BodyMedium16Grey(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 16.sp,
            color = Grey03Color
        ),
        modifier = modifier,
        textAlign = textAlign
    )
}

@Composable
fun BodyMedium12Grey(
    text: String,
    color: Color,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 12.sp,
            color = color,
            fontWeight = fontWeight
        ),
        modifier = modifier,
        textAlign = textAlign
    )
}

@Composable
fun BodySmall(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier
    )
}

@Composable
fun LabelLargeGrey(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(color = Grey03Color),
        modifier = modifier,
        textAlign = textAlign
    )
}

@Composable
fun LabelMedium(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier,
        textAlign = textAlign
    )
}

@Composable
fun LabelSmall(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier,
        textAlign = textAlign
    )
}
