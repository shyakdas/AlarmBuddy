package com.quirkyalarm.screens.nextGen.menuoption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.R
import com.quirkyalarm.databinding.FragmentNgPrivacyPolicyBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for displaying the privacy policy in the NgPrivacyPolicyFragment UI.
 * Implements the View.OnClickListener interface.
 */
@AndroidEntryPoint
class NgPrivacyPolicyFragment : Fragment(), View.OnClickListener {

    // Binding instance for the fragment's layout.
    private lateinit var privacyPolicyBinding: FragmentNgPrivacyPolicyBinding

    /**
     * Inflates the layout for the Privacy Policy fragment and initializes the binding.
     * This function is responsible for creating the user interface of the Privacy Policy fragment.
     * It inflates the corresponding layout using the provided layout inflater and associates
     * the inflated views with the binding object. The binding object allows easy access to the
     * views within the layout, simplifying UI manipulation.
     *
     * @param inflater The layout inflater to use for inflating the layout.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return The root view of the inflated layout for the Privacy Policy fragment.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        privacyPolicyBinding = FragmentNgPrivacyPolicyBinding.inflate(inflater, container, false)
        return privacyPolicyBinding.root
    }

    /**
     * Called when the view hierarchy of the fragment is created and the associated view is available.
     * This function is responsible for initializing the Privacy Policy fragment's user interface and
     * performing necessary setup actions. It is called after the view is created, allowing interaction
     * with the UI elements and performing any initial data loading or setup.
     * @param view The root view of the fragment's layout.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Initialize UI event listeners and setup user interactions.
        initListener()
        // Load the Privacy Policy content or perform related initialization tasks.
        loadPrivacyPolicy()
    }

    /**
     * Initializes event listeners for user interactions in the Privacy Policy fragment.
     *
     * This function sets up event listeners for specific UI elements within the Privacy Policy
     * fragment's layout. It associates click listeners with relevant views, enabling the handling
     * of user interactions such as button clicks.
     */
    private fun initListener() {
        // Set a click listener for the back button in the privacy policy toolbar.
        privacyPolicyBinding.privacyPolicyToolbar.privacyPolicyBackButton.setOnClickListener(this)
    }

    /**
     * Loads the Privacy Policy content into a WebView in the Privacy Policy fragment.
     *
     * This function is responsible for displaying the Privacy Policy content within a WebView
     * located in the Privacy Policy fragment's layout. It loads the content from a local asset file
     * named "privacy.html" and displays it in the WebView for the user to view.
     */
    private fun loadPrivacyPolicy() {
        // Load the Privacy Policy content from the "privacy.html" asset file into the WebView.
        privacyPolicyBinding.alarmBuddyPrivacyPolicy.loadUrl("file:///android_asset/privacy.html")
    }

    /**
     * Handles click events for specific UI elements in the Privacy Policy fragment.
     *
     * This function is responsible for responding to click events from user interactions with
     * UI elements within the Privacy Policy fragment. It uses a when statement to determine
     * which view was clicked based on its ID and performs the corresponding action.
     *
     * @param view The clicked UI element, if any.
     */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.privacyPolicyBackButton -> {
                // Navigate back to the previous screen when the privacy policy back button is clicked.
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }
}