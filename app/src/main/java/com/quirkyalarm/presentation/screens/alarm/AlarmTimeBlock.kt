package com.quirkyalarm.presentation.screens.alarm

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import com.quirkyalarm.R
import com.quirkyalarm.theme.BrandColor
import com.quirkyalarm.theme.WhiteColor

@Composable
fun AlarmTimeBlock() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(16.dp), // Rounded corners
        shadowElevation = 4.dp,
        color = WhiteColor
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_ng_clock),
                contentDescription = "Alarm Icon",
                tint = BrandColor
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "8:01 PM",
                style = MaterialTheme.typography.headlineSmall.copy(color = BrandColor)
            )
        }
    }
}
