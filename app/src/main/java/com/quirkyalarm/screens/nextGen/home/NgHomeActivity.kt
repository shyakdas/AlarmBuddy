package com.quirkyalarm.screens.nextGen.home

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.quirkyalarm.R
import com.quirkyalarm.databinding.ActivityNgHomeBinding
import com.quirkyalarm.screens.nextGen.intro.NgIntroWelcomeFragment
import com.quirkyalarm.screens.nextGen.menuoption.NgMenuOptionFragment
import com.quirkyalarm.screens.splash.viewmodel.SplashViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * An Activity class representing the home screen in the NgHomeActivity UI.
 * Implements the View.OnClickListener interface.
 */
@AndroidEntryPoint
class NgHomeActivity : AppCompatActivity(), View.OnClickListener {

    /**
     * Binding instance for the main layout of the activity.
     * This variable is initialized later using ViewBinding.
     */
    private lateinit var ngHomeBinding: ActivityNgHomeBinding

    private val homeViewModel: NgHomeViewModel by viewModels()

    /**
     * Called when the activity is created.
     * Initializes the layout using ViewBinding, adds initial fragments, and sets up click listeners.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Handle the splash screen transition.
        installSplashScreen()
        // Inflate the layout using ViewBinding
        ngHomeBinding = ActivityNgHomeBinding.inflate(layoutInflater)
        setContentView(ngHomeBinding.root)
        lifecycleScope.launchWhenStarted {
            homeViewModel.isFirstTimeUserFlow.collectLatest { isFirstTimeUser ->
                if (isFirstTimeUser) {
                    // Open Introduction Screen
                    initIntroWelcomeFragment()
                } else {
                    // Open Home Screen
                    // Initialize and display the 'NgNewAlarmFragment'
                    initAddAlarmFragment()
                    // Initialize and display the initial home fragment
                    initAlarmFragment()
                    // Set up click listener for the 'threeDotsImageView' in the toolbar
                    initClickListener()
                }
            }
        }
    }

    /**
     * Initializes a click listener for the 'threeDotsImageView' in the toolbar.
     * The listener is set to the current class (presumably implementing View.OnClickListener).
     */
    private fun initClickListener() {
        // Set an OnClickListener for the 'threeDotsImageView' in the toolbar
        ngHomeBinding.toolBar.threeDotsImageView.setOnClickListener(this)
    }

    /**
     * Initializes and displays the 'NgEmptyAlarmFragment' (presumably the home fragment) within the designated frame in the layout.
     * This function replaces any existing fragment and adds the transaction to the back stack.
     */
    private fun initEmptyAlarmFragment() {
        // Create an instance of the 'NgEmptyFragment'
        val emptyAlarmFragment = NgEmptyAlarmFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = supportFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgEmptyFragment'
        fragmentTransaction.replace(ngHomeBinding.activityFrame.id, emptyAlarmFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes and displays the 'NgAlarmFragment' within the designated frame in the layout.
     * This function replaces any existing fragment and adds the transaction to the back stack.
     */
    private fun initAlarmFragment() {
        // Create an instance of the 'NgAlarmFragment'
        val alarmFragment = NgAlarmFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = supportFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgAlarmFragment'
        fragmentTransaction.replace(ngHomeBinding.activityFrame.id, alarmFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes and displays the 'NgNewAlarmFragment' within the designated frame in the layout.
     * This function replaces any existing fragment and adds the transaction to the back stack.
     */
    private fun initAddAlarmFragment() {
        // Create an instance of the 'NgNewAlarmFragment'
        val addAlarmFragment = NgNewAlarmFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = supportFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgNewAlarmFragment'
        fragmentTransaction.replace(ngHomeBinding.newAlarmButtonFrame.id, addAlarmFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Called when a view within the activity is clicked.
     * Handles click events based on the view's ID.
     * @param view The clicked view.
     */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.threeDotsImageView -> {
                // Open the menu option fragment when the three dots image view is clicked
                openMenuOptionFragment()
            }
            // Add more cases for other views' click handling if needed
        }
    }

    /**
     * Opens the 'NgMenuOptionFragment' as a dialog.
     * Creates an instance of the fragment and displays it using the support fragment manager.
     */
    private fun openMenuOptionFragment() {
        // Create an instance of the 'NgMenuOptionFragment'
        val menuOptionFragment = NgMenuOptionFragment()
        // Show the fragment as a dialog using the support fragment manager
        menuOptionFragment.show(supportFragmentManager, menuOptionFragment.tag)
    }

    private fun initIntroWelcomeFragment() {
        // Create an instance of the 'NgIntroWelcomeFragment'
        val introWelcomeFragment = NgIntroWelcomeFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = supportFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgIntroWelcomeFragment'
        fragmentTransaction.replace(ngHomeBinding.alarmBuddyFrame.id, introWelcomeFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }
}