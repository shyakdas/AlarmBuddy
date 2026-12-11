package com.quirkyalarm.presentation.screens.alarm

import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.quirkyalarm.R
import com.quirkyalarm.presentation.screens.common.TimeWithDottedLine
import com.quirkyalarm.theme.Dimens
import com.quirkyalarm.theme.WhiteColor
import java.util.Calendar

/**
 * AlarmTimeBlock is a composable function that displays a block with an alarm icon and time.
 * It uses a Surface to provide a background with rounded corners and shadow.
 * Inside the Surface, a Row is used to arrange the icon and time horizontally.
 * The time is displayed with a dotted line underneath it.
 */
@Composable
fun AlarmTimeBlock(viewModel: AlarmViewModel) {
    val context = LocalContext.current
    val currentTime by viewModel.currentTime.collectAsState()
    val calendar = remember { Calendar.getInstance() }
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        TimePickerDialog(
            context,
            { _, selectedHour: Int, selectedMinute: Int ->
                viewModel.updateSelectedTime(selectedHour, selectedMinute)
            },
            hour,
            minute,
            DateFormat.is24HourFormat(context)
        ).show()

        showDialog = false
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.dp8)
            .clickable { showDialog = true },
        shape = RoundedCornerShape(Dimens.dp16),
        shadowElevation = Dimens.dp4,
        color = WhiteColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.dp16, vertical = Dimens.dp16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ng_clock),
                contentDescription = stringResource(R.string.alarm_icon_content_description),
                modifier = Modifier.size(Dimens.dp56),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(Dimens.dp16))

            TimeWithDottedLine(time = currentTime)
        }
    }
}
