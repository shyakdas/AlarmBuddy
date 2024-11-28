package com.quirkyalarm.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.quirkyalarm.R

@Composable
fun EmptyScreen() {
    Box(modifier = Modifier
        .fillMaxSize()
        .background(White)) {
        Image(painter = painterResource(R.drawable.ic_ng_empty_alarm), contentDescription = null)
    }
}

@Composable
@Preview
fun EmptyScreenPreview() {
    EmptyScreen()
}
