package com.quirkyalarm.presentation.screens.common

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.quirkyalarm.R
import com.quirkyalarm.navigation.Screen
import com.quirkyalarm.theme.BrandColor
import com.quirkyalarm.theme.Dimens
import com.quirkyalarm.theme.WhiteColor
import kotlinx.coroutines.delay

/**
 * A button that smoothly transforms into a smaller shape,
 * plays an animation, and then navigates to a new screen.
 *
 * When clicked:
 * 1. The button shrinks into a circular shape.
 * 2. A brief animation (pulse effect) provides feedback.
 * 3. A checkmark icon appears with a bounce effect.
 * 4. The button fades out before navigating to the next screen.
 *
 * @param navController The navigation controller used for screen transitions.
 * @param buttonTitle The text displayed on the button before the animation starts.
 * @param showIcon Determines whether the add icon should be displayed alongside the text.
 */
@Composable
fun AnimatedButton(
    navController: NavController? = null,
    buttonTitle: String = "",
    showIcon: Boolean = true
) {
    var isClicked by remember { mutableStateOf(false) }
    var showCheckmark by remember { mutableStateOf(false) }

    val buttonWidth by animateDpAsState(
        targetValue = when {
            // Change the button width based on the state
            isClicked && !showCheckmark -> Dimens.dp56
            // Show the checkmark
            showCheckmark -> Dimens.dp160
            // Default size
            else -> Dimens.dp280
        },
        animationSpec = tween(durationMillis = 500)
    )

    val shape by animateDpAsState(
        targetValue = if (isClicked) Dimens.dp50 else Dimens.dp28,
        animationSpec = tween(durationMillis = 500)
    )

    val alpha by animateFloatAsState(
        targetValue = if (showCheckmark) 0f else 1f,
        animationSpec = tween(durationMillis = 500)
    )

    LaunchedEffect(isClicked) {
        if (isClicked) {
            delay(600)
            showCheckmark = true
            delay(400)
            navController?.navigate(Screen.NewAlarm.route)
        }
    }

    Button(
        onClick = { isClicked = true },
        colors = ButtonDefaults.buttonColors(containerColor = BrandColor),
        shape = RoundedCornerShape(shape),
        modifier = Modifier
            .width(buttonWidth)
            .height(Dimens.dp56)
            .alpha(alpha)
    ) {
        if (showCheckmark) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(R.string.new_alarm_icon_content_description),
                tint = WhiteColor,
                modifier = Modifier.size(Dimens.dp28)
            )
        } else if (!isClicked) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showIcon) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = WhiteColor
                    )
                }
                Spacer(modifier = Modifier.width(Dimens.dp8))
                Text(text = buttonTitle, color = WhiteColor)
            }
        }
    }
}

/**
 * Preview function for the AnimatedNewAlarmButton.
 * This allows us to see the button in the Android Studio preview window.
 */
@Preview(showBackground = true)
@Composable
fun AnimatedNewAlarmButtonPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedButton()
        }
    }
}
