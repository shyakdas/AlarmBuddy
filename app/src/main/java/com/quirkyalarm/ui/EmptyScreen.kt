import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.quirkyalarm.R
import com.quirkyalarm.ui.theme.Dimens
import com.quirkyalarm.ui.theme.GreyO1Color
import com.quirkyalarm.ui.theme.Heading20Grey
import com.quirkyalarm.ui.theme.LabelLargeGrey

/**
 * Composable function that displays an empty state screen.
 *
 * This screen is used when there are no alarms available. It includes:
 * - A centered column with an empty alarm illustration.
 * - A heading text indicating no alarms exist.
 * - A description text for additional context.
 *
 * The background color is set to `GreyO1Color` to match the app theme.
 */
@Composable
fun EmptyScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GreyO1Color),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(R.drawable.ic_ng_empty_alarm),
                contentDescription = stringResource(R.string.empty_alarm_icon_content_description),
                modifier = Modifier
                    .fillMaxWidth(Dimens.EmptyAlarmImageWidthFraction)
                    .aspectRatio(Dimens.EmptyAlarmImageAspectRatio)
                    .padding(bottom = Dimens.dp16)
            )

            Heading20Grey(
                text = stringResource(R.string.empty_alarms_title), textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(Dimens.dp8))

            LabelLargeGrey(
                text = stringResource(R.string.empty_alarms_title_description),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Preview function for `EmptyScreen`.
 */
@Composable
@Preview(showBackground = true)
fun EmptyScreenPreview() {
    EmptyScreen()
}
