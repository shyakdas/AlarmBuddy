package com.quirkyalarm.presentation.screens.common

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.quirkyalarm.theme.BrandColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomAppBar(title: String, navController: NavController) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontSize = 18.sp,
                color = Color.White
            )
        },
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BrandColor,
            titleContentColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
