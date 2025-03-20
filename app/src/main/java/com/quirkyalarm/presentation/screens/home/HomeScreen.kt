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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.quirkyalarm.R
import com.quirkyalarm.presentation.screens.common.AnimatedButton
import com.quirkyalarm.presentation.screens.common.AppBar
import com.quirkyalarm.presentation.screens.common.MenuItemBottomSheet
import com.quirkyalarm.presentation.screens.home.HomeViewModel
import com.quirkyalarm.theme.AppTheme
import com.quirkyalarm.theme.Dimens
import com.quirkyalarm.theme.WhiteColor

/**
 * The main screen of the app that contains the top app bar, bottom navigation, and content area.
 * Also manages the bottom sheet visibility.
 *
 * @param navController The NavController for handling navigation.
 * @param viewModel The ViewModel for managing UI-related logic, injected via Hilt.
 */
@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel = hiltViewModel()) {
    AppTheme {
        var showBottomSheet by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                AppBar(
                    onMenuClick = { showBottomSheet = true }
                )
            },
            bottomBar = {
                BottomBar(navController)
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Displays an empty screen when no content is available
                EmptyScreen()
            }
        }

        // Handles the bottom sheet UI separately
        BottomSheetHandler(
            showBottomSheet = showBottomSheet,
            onDismiss = { showBottomSheet = false },
            viewModel = viewModel
        )
    }
}

/**
 * The bottom bar component containing a button to navigate to the "New Alarm" screen.
 *
 * @param navController The NavController for navigation.
 */
@Composable
fun BottomBar(navController: NavController) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = WhiteColor,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.dp20),
            contentAlignment = Alignment.Center
        ) {
            AnimatedButton(
                navController = navController,
                buttonTitle = stringResource(R.string.new_alarm),
                showIcon = true
            )
        }
    }
}

/**
 * Handles the bottom sheet UI and manages its interaction with the ViewModel.
 * Provides necessary action callbacks for menu items in the bottom sheet.
 *
 * @param showBottomSheet A boolean flag to control the visibility of the bottom sheet.
 * @param onDismiss A callback function triggered when the bottom sheet is dismissed.
 * @param viewModel The ViewModel to handle interactions and business logic.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetHandler(
    showBottomSheet: Boolean,
    onDismiss: () -> Unit,
    viewModel: HomeViewModel
) {
    val sheetState = rememberModalBottomSheetState()
    val context = LocalContext.current

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            dragHandle = null
        ) {
            MenuItemBottomSheet(
                onPrivacyPolicyClick = { viewModel.openUrl(context, "https://google.com") },
                onRateUsClick = { viewModel.openPlayStore(context) },
                onVersionClick = {
                    // TODO: Implement some animation
                }
            )
        }
    }
}