package com.quirkyalarm.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import com.quirkyalarm.R
import com.quirkyalarm.ui.theme.BrandColor

@Composable
fun MenuItemBottomSheet() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(vertical = 16.dp)
    ) {
        BottomSheetItem(
            icon = R.drawable.ic_ng_privacy_policy,
            text = "Privacy Policy",
            onClick = { /* Handle Privacy Policy click */ }
        )

        Divider(color = Color.LightGray, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

        BottomSheetItem(
            icon = R.drawable.ic_ng_rateus,
            text = "Rate Us",
            onClick = { /* Handle Rate Us click */ }
        )

        HorizontalDivider(color = Color.LightGray, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

        BottomSheetItem(
            icon = R.drawable.ic_ng_info,
            text = "Version 1.0.2",
            isVersionInfo = true
        )
    }
}

@Composable
fun BottomSheetItem(icon: Int, text: String, isVersionInfo: Boolean = false, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isVersionInfo) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = text,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = if (isVersionInfo) FontWeight.Normal else FontWeight.SemiBold,
            color = if (isVersionInfo) Color.Gray else BrandColor,
            textAlign = TextAlign.Start
        )
    }
}
