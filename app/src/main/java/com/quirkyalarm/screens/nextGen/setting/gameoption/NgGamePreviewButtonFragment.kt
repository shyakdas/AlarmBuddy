package com.quirkyalarm.screens.nextGen.setting.gameoption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.R
import com.quirkyalarm.databinding.FragmentNgPreviewButtonBinding
import com.quirkyalarm.screens.nextGen.setting.gamepreview.NgGamePreviewFragment
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for displaying a game preview button in the NgGamePreviewButtonFragment UI.
 */
@AndroidEntryPoint
class NgGamePreviewButtonFragment : Fragment(), View.OnClickListener {

    // Late-initialized variable to hold the binding object for the Choose Buddy fragment's layout.
    private lateinit var gamePreviewButtonFragment: FragmentNgPreviewButtonBinding

    /**
     * Called when the fragment's view is being created. Inflates the layout for the game preview button
     * feature and returns the root view.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The root View of the inflated layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        gamePreviewButtonFragment = FragmentNgPreviewButtonBinding.inflate(inflater, container, false)
        return gamePreviewButtonFragment.root
    }

    /**
     * Called when the view hierarchy is created for the fragment.
     * This function is used to perform initialization after the view has been created.
     * In this case, it initializes the click listener for the specific views within the layout.
     *
     * @param view The root view of the fragment's layout.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    /**
     * Initializes the click listener for a specific view within the layout.
     * This function sets up a click listener for the 'gamePreviewLayout' view to respond
     * to click events by calling the 'onClick' function of the current class.
     */
    private fun initListener() {
        // Set a click listener for the 'gamePreviewLayout' view
        gamePreviewButtonFragment.gamePreviewLayout.setOnClickListener(this)
    }

    /**
     * Handles click events from various views within the layout.
     * This function checks the ID of the clicked view and performs corresponding actions.
     * In this case, it initializes and displays the 'GamePreviewFragment' when the
     * 'gamePreviewLayout' is clicked.
     *
     * @param view The clicked view.
     */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.gamePreviewLayout -> {
                // Initialize and display the 'GamePreviewFragment'
                initGamePreviewFragment()
            }
        }
    }

    /**
     * Initializes and displays the 'GamePreviewFragment' within the current activity's layout.
     * This function performs the following steps:
     * 1. Creates an instance of the 'GamePreviewFragment'.
     * 2. Obtains the child FragmentManager to manage fragments within the current activity.
     * 3. Initiates a transaction to replace the currently displayed fragment.
     * 4. Replaces the existing fragment with the newly created 'GamePreviewFragment'.
     * 5. Adds the transaction to the back stack, enabling navigation back to the previous state.
     * 6. Commits the transaction to apply the changes to the UI.
     */
    private fun initGamePreviewFragment(){
        // Create an instance of the 'GamePreviewFragment'
        val gamePreviewFragment = NgGamePreviewFragment()
        // Get the 'Child FragmentManager' to manage fragments
        val fragmentManager = requireActivity().supportFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'GamePreviewFragment'
        fragmentTransaction.replace(R.id.alarmBuddyFrame, gamePreviewFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }
}