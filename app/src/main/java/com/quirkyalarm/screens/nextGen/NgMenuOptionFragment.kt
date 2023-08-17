package com.quirkyalarm.screens.nextGen

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.quirkyalarm.BuildConfig
import com.quirkyalarm.R
import com.quirkyalarm.databinding.NgOptionMenuBottomsheetBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A BottomSheetDialogFragment class representing a menu option in the NgMenuOptionFragment UI.
 * Implements the View.OnClickListener interface.
 */
@AndroidEntryPoint
class NgMenuOptionFragment : BottomSheetDialogFragment(), View.OnClickListener {

    // Binding instance for the fragment's layout.
    private lateinit var menuOptionFragmentBinding: NgOptionMenuBottomsheetBinding

    /**
     * Called to create the view hierarchy associated with the fragment.
     * Initializes the layout using ViewBinding.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return The View for the fragment's UI.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        // Inflate the layout using ViewBinding
        menuOptionFragmentBinding = NgOptionMenuBottomsheetBinding.inflate(inflater, container, false)
        return menuOptionFragmentBinding.root
    }

    /**
     * Called when the view hierarchy of the menu option fragment is created and the associated view is available.
     *
     * This function is responsible for initializing the user interface and event listeners of the
     * menu option fragment. It is called after the view is created, allowing interaction with the
     * UI elements and setting up event listeners for user interactions on various menu options.
     *
     * @param view The root view of the fragment's layout.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
        setLatestBuildNumber()
    }

    /**
     * Initializes event listeners for user interactions in the menu option fragment.
     *
     * This function sets up event listeners for specific UI elements within the menu option
     * fragment's layout. It associates the click listener (this) with various views,
     * enabling the handling of user interactions such as clicks on different menu options.
     */
    private fun initListener() {
        // Set a click listener for the "Privacy Policy" option.
        menuOptionFragmentBinding.privacyPolicyView.setOnClickListener(this)
        // Set a click listener for the "Rate Us" option.
        menuOptionFragmentBinding.rateUsView.setOnClickListener(this)
    }

    /**
     * Creates and returns a bottom sheet dialog instance to be displayed.
     * @param savedInstanceState The saved state of the fragment, containing any previously saved data.
     * @return A BottomSheetDialog instance configured with the given context and theme.
     */
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        BottomSheetDialog(requireContext(), theme)

    /**
     * Returns the theme resource ID to be used for the BottomSheetDialog.
     * @return The resource ID of the theme for the BottomSheetDialog.
     */
    override fun getTheme(): Int {
        return R.style.BottomSheetDialogTheme
    }

    /**
     * Handles click events for specific UI elements in the menu option fragment.
     *
     * This function is responsible for responding to click events from user interactions with
     * UI elements within the menu option fragment's layout. It uses a when statement to determine
     * which view was clicked based on its ID and performs the corresponding action.
     *
     * @param view The clicked UI element, if any.
     */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.privacyPolicyView -> {
                // Open the Privacy Policy fragment and dismiss the current fragment
                openPrivacyPolicy()
                dismissNow()
            }

            R.id.rateUsView -> {
                // Open AlarmBuddy in PlayStore to rate
                navigateToPlayStore()
                dismissNow()
            }
        }
    }

    /**
     * Opens the 'NgPrivacyPolicy' fragment to display the Privacy Policy.
     *
     * This function is responsible for navigating to the 'NgPrivacyPolicy' fragment to display the
     * Privacy Policy content. It creates an instance of the 'NgPrivacyPolicy' fragment, starts a
     * transaction to replace the current fragment with the 'NgPrivacyPolicy' fragment, adds the
     * transaction to the back stack to allow navigation back, and commits the transaction to apply
     * the changes.
     */
    private fun openPrivacyPolicy() {
        // Create an instance of the 'NgPrivacyPolicyFragment'
        val privacyPolicyFragment = NgPrivacyPolicyFragment()
        // Get the 'Child FragmentManager' to manage fragments
        val fragmentManager = requireActivity().supportFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgPrivacyPolicy'
        fragmentTransaction.replace(R.id.alarmBuddyFrame, privacyPolicyFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Navigates the user to the Play Store page for the app.
     *
     * This function attempts to open the Play Store app on the device to show the app's details page.
     * If the Play Store app is not available, it falls back to opening the app's details page on the
     * Play Store website.
     */
    private fun navigateToPlayStore() {
        // Get the package name of the app
        val appPackageName: String = requireActivity().packageName
        try {
            // Try to open the Play Store app to show the app's details page
            requireActivity().startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$appPackageName")))
        } catch (exception: ActivityNotFoundException) {
            // If Play Store app is not available, open the app's details page on Play Store website
            requireActivity().startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$appPackageName")))
        }
    }

    /**
     * Sets the latest build number in the information TextView.
     *
     * This function is responsible for updating the information TextView with the latest
     * version name (build number) of the app. It retrieves the version name from the
     * BuildConfig and combines it with a string resource to display the version information.
     */
    private fun setLatestBuildNumber() {
        // Concatenate the version name from BuildConfig with the version label resource
        // to display the latest build number in the information TextView.
        menuOptionFragmentBinding.infoText.text = getString(R.string.VERSION).plus(" ").plus(BuildConfig.VERSION_NAME)
    }
}