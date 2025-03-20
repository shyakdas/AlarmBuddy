package com.quirkyalarm.presentation.screens.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.LightGray
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.quirkyalarm.BuildConfig
import com.quirkyalarm.R
import com.quirkyalarm.theme.BodyMedium16BrandColor
import com.quirkyalarm.theme.BodyMedium16Grey
import com.quirkyalarm.theme.Dimens
import com.quirkyalarm.theme.WhiteColor

/**
 * A bottom sheet containing menu items such as Privacy Policy, Rate Us, and App Version.
 *
 * @param onPrivacyPolicyClick Callback when Privacy Policy is clicked.
 * @param onRateUsClick Callback when Rate Us is clicked.
 * @param onVersionClick Callback when Version Info is clicked.
 */
@Composable
fun MenuItemBottomSheet(
    onPrivacyPolicyClick: () -> Unit,
    onRateUsClick: () -> Unit,
    onVersionClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                WhiteColor,
                shape = RoundedCornerShape(topStart = Dimens.dp24, topEnd = Dimens.dp24)
            )
            .padding(vertical = Dimens.dp24)
    ) {
        BottomSheetItem(
            icon = R.drawable.ic_ng_privacy_policy,
            text = stringResource(R.string.privacy_policy),
            onClick = onPrivacyPolicyClick
        )

        HorizontalDivider(
            color = LightGray,
            thickness = Dimens.dp1,
            modifier = Modifier.padding(horizontal = Dimens.dp16)
        )

        BottomSheetItem(
            icon = R.drawable.ic_ng_rateus,
            text = stringResource(R.string.rate_us),
            onClick = onRateUsClick
        )

        HorizontalDivider(
            color = LightGray,
            thickness = Dimens.dp1,
            modifier = Modifier.padding(horizontal = Dimens.dp16)
        )

        BottomSheetItem(
            icon = R.drawable.ic_ng_info,
            text = stringResource(R.string.version_format, BuildConfig.VERSION_NAME),
            isVersionInfo = true,
            onClick = onVersionClick
        )
    }
}

/**
 * A reusable component representing an item in the bottom sheet.
 *
 * @param icon The resource ID of the icon to display.
 * @param text The text label for the item.
 * @param isVersionInfo If true, disables click functionality.
 * @param onClick The callback to invoke when clicked. Can be null for non-clickable items.
 */
@Composable
fun BottomSheetItem(
    icon: Int,
    text: String,
    isVersionInfo: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isVersionInfo) { onClick?.invoke() }
            .padding(horizontal = Dimens.dp20, vertical = Dimens.dp20),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = text,
            modifier = Modifier.size(Dimens.dp24)
        )
        Spacer(modifier = Modifier.width(Dimens.dp12))
        if (isVersionInfo) {
            BodyMedium16Grey(
                text = text,
                textAlign = TextAlign.Center
            )
        } else {
            BodyMedium16BrandColor(
                text = text,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Preview for `MenuItemBottomSheet` with sample click handlers.
 */
@Preview(showBackground = true)
@Composable
fun PreviewMenuItemBottomSheet() {
    MenuItemBottomSheet(
        onPrivacyPolicyClick = { /* No-op */ },
        onRateUsClick = { /* No-op */ },
        onVersionClick = { /* No-op */ }
    )
}

/**
 * Preview for `BottomSheetItem` with sample data.
 */
@Preview(showBackground = true)
@Composable
fun PreviewBottomSheetItem() {
    BottomSheetItem(
        icon = R.drawable.ic_ng_privacy_policy,
        text = "Privacy Policy",
        onClick = { /* No-op */ }
    )
}
