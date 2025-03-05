import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.quirkyalarm.ui.AppBar
import com.quirkyalarm.ui.MenuItemBottomSheet
import com.quirkyalarm.ui.theme.BlackColor
import com.quirkyalarm.ui.theme.NewAlarmButton
import com.quirkyalarm.ui.theme.WhiteColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val systemUiController = rememberSystemUiController()
    val isDarkTheme = isSystemInDarkTheme()
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    LaunchedEffect(isDarkTheme) {
        systemUiController.setSystemBarsColor(
            color = if (isDarkTheme) BlackColor else WhiteColor,
            darkIcons = !isDarkTheme
        )
    }

    Scaffold(
        topBar = {
            AppBar(
                onMenuClick = {
                    showBottomSheet = true
                }
            )
        },

        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = WhiteColor,
                shadowElevation = 8.dp // Adds elevation to create shadow effect
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    NewAlarmButton(onClick = {
                        navController.navigate("new_alarm")
                    }, text = "New Alarm", showIcon = true)
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            EmptyScreen()
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            dragHandle = null
        ) {
            MenuItemBottomSheet()
        }
    }
}
