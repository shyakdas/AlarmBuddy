package com.quirkyalarm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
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
fun BodyMedium20(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 20.sp),
        modifier = modifier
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
fun LabelLarge(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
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

@Preview(showBackground = true)
@Composable
fun TextComponentsPreview() {
    AppTheme {
        Heading1("Heading 1")
        Heading2("Heading 2")
        Heading3("Heading 3")
        BodyLarge("Body Large")
        BodyMedium("Body Medium")
        BodySmall("Body Small")
        LabelLarge("Label Large")
        LabelMedium("Label Medium")
        LabelSmall("Label Small")
    }
}
