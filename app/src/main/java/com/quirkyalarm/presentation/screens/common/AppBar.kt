package com.quirkyalarm.presentation.screens.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.quirkyalarm.R
import com.quirkyalarm.theme.BodyMedium20White
import com.quirkyalarm.theme.BrandColor
import com.quirkyalarm.theme.Dimens
import com.quirkyalarm.theme.WhiteColor

/**
 * Composable function for the AppBar (TopAppBar) in the application.
 *
 * This AppBar displays the application title using `BodyMedium20` and includes an
 * action button with a menu icon. The icon triggers the `onMenuClick` callback when clicked.
 *
 * Key Features:
 * - Uses `BodyMedium20` for the title with a dynamic string resource.
 * - Includes a `MoreVert` menu icon with a customizable click action.
 * - Styled with colors defined in the theme (`BrandColor` for the background).
 * - Uses predefined dimensions from `Dimens.kt` to maintain consistency.
 *
 * @param onMenuClick Callback function that gets triggered when the menu icon is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(onMenuClick: () -> Unit) {
    TopAppBar(
        title = {
            BodyMedium20White(
                text = stringResource(R.string.app_name),
                modifier = Modifier
            )
        },
        actions = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.menu_icon_description),
                    tint = WhiteColor,
                    modifier = Modifier.size(Dimens.dp24)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BrandColor,
            titleContentColor = WhiteColor,
            actionIconContentColor = WhiteColor
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Preview function for the AppBar component.
 *
 * The preview displays the TopAppBar with the title and menu icon, ensuring the UI
 * looks as expected when integrated into the app.
 */
@Preview(showBackground = true)
@Composable
fun AppBarPreview() {
    AppBar { }
}
