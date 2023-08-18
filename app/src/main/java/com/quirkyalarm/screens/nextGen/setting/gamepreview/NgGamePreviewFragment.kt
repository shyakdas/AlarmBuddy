package com.quirkyalarm.screens.nextGen.setting.gamepreview

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgGamePreviewBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NgGamePreviewFragment : Fragment() {

    // Declare a late init variable to hold the binding for the fragment's layout
    private lateinit var gamePreviewFragment: FragmentNgGamePreviewBinding

    /**
     * Called to create the view hierarchy associated with the fragment.
     * This function inflates the layout using the provided inflater and binding,
     * then returns the root view of the inflated layout.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container If non-null, this is the parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The root view of the fragment's layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        gamePreviewFragment = FragmentNgGamePreviewBinding.inflate(inflater, container, false)
        return gamePreviewFragment.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }

    /**
     * Initializes and displays the 'FindTheBuddyGameFragment'.
     */
    private fun initFindTheBuddyGameFragment() {
        // Create an instance of the 'NgFindTheBuddyGameFragment'
        val findTheBuddyGameFragment = NgFindTheBuddyGameFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgFindTheBuddyGameFragment'
        fragmentTransaction.replace(gamePreviewFragment.gamePreviewFrame.id, findTheBuddyGameFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes and displays the 'CatchTheBuddyGameFragment'.
     */
    private fun initCatchTheBuddyGameFragment() {
        // Create an instance of the 'NgCatchTheBuddyGameFragment'
        val catchTheBuddyGame = NgCatchTheBuddyGameFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgCatchTheBuddyGameFragment'
        fragmentTransaction.replace(gamePreviewFragment.gamePreviewFrame.id, catchTheBuddyGame)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }
}