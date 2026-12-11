package com.quirkyalarm.presentation.screens.alarm

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.quirkyalarm.R
import com.quirkyalarm.presentation.screens.common.CustomAppBar
import com.quirkyalarm.theme.BodyMedium16Grey
import com.quirkyalarm.theme.Dimens
import com.quirkyalarm.theme.NewAlarmButton
import com.quirkyalarm.theme.WhiteColor

@Composable
fun NewAlarmOptionScreen(
    navController: NavController,
    viewModel: AlarmViewModel = hiltViewModel()
) {
    Scaffold(
        topBar = { CustomAppBar(title = "Options", navController = navController) },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = WhiteColor,
                shadowElevation = Dimens.dp8
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Dimens.dp24),
                    contentAlignment = Alignment.Center
                ) {
                    NewAlarmButton(
                        onClick = {},
                        text = stringResource(R.string.save_alarm),
                        showIcon = false
                    )
                }
            }
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = WhiteColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.dp16)
                    .verticalScroll(rememberScrollState())
            ) {
                SectionHeader(stringResource(R.string.alarm_time))
                AlarmTimeBlock(viewModel = viewModel)
                Spacer(modifier = Modifier.height(Dimens.dp16))

                SectionHeader(stringResource(R.string.game_options))
                GameOptionsBlock(viewModel = viewModel)
                Spacer(modifier = Modifier.height(Dimens.dp16))

                SectionHeader(stringResource(R.string.other_options))
                OtherOptionsBlock(alarmViewModel = viewModel)

                Spacer(modifier = Modifier.height(Dimens.dp30))
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    BodyMedium16Grey(
        text = title,
        textAlign = TextAlign.Start,
        modifier = modifier
            .padding(bottom = Dimens.dp8)
            .padding(horizontal = Dimens.dp8)
    )
}
