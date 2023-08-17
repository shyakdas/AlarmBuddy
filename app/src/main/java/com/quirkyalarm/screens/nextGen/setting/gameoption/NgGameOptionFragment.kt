package com.quirkyalarm.screens.nextGen.setting.gameoption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgGameOptionBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for managing game options in the NgGameOptionFragment UI.
 */
@AndroidEntryPoint
class NgGameOptionFragment : Fragment() {

    // Binding instance for the fragment's layout.
    private lateinit var gameOptionBindingFragment: FragmentNgGameOptionBinding

    /**
     * Called when the fragment's view is being created. Initializes and inflates the layout for the 'NgGameOptionFragment'.
     *
     * @param inflater The LayoutInflater object that can be used to inflate views.
     * @param container If non-null, this is the parent view that the fragment's UI will be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return The root view of the inflated layout.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        gameOptionBindingFragment = FragmentNgGameOptionBinding.inflate(inflater, container, false)
        return gameOptionBindingFragment.root
    }

    /**
     * Called when the view has been created. Initializes the different fragments used in the Choose Your Buddy feature.
     *
     * @param view The created view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initChooseYourBuddyFragment()
        initPickYourGameFragment()
        initSetDifficultyFragment()
        initSetGamePreviewButtonFragment()
    }

    /**
     * Initializes the Choose Your Buddy fragment by replacing the current fragment with 'NgChooseBuddyFragment'.
     */
    private fun initChooseYourBuddyFragment() {
        // Create an instance of the 'NgChooseBuddyFragment'
        val chooseFragment = NgChooseBuddyFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgChooseBuddyFragment'
        fragmentTransaction.replace(gameOptionBindingFragment.chooseBuddyFrame.id, chooseFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes the Pick Your Game fragment by replacing the current fragment with 'NgPickGameFragment'.
     */
    private fun initPickYourGameFragment() {
        // Create an instance of the 'NgPickGameFragment'
        val pickGameFragment = NgPickGameFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgPickGameFragment'
        fragmentTransaction.replace(gameOptionBindingFragment.pickGameFrame.id, pickGameFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes the Set Difficulty fragment by replacing the current fragment with 'NgSetDifficultyFragment'.
     */
    private fun initSetDifficultyFragment() {
        // Create an instance of the 'NgSetDifficultyFragment'
        val setDifficultyFragment = NgSetDifficultyFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgSetDifficultyFragment'
        fragmentTransaction.replace(gameOptionBindingFragment.setDifficultyFrame.id, setDifficultyFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }


    /**
     * Initializes the Set Game Preview Button fragment by replacing the current fragment with 'initSetGamePreviewButtonFragment'.
     */
    private fun initSetGamePreviewButtonFragment() {
        // Create an instance of the 'NgGamePreviewButtonFragment'
        val gamePreviewButtonFragment = NgGamePreviewButtonFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgGamePreviewButtonFragment'
        fragmentTransaction.replace(gameOptionBindingFragment.gamePreviewFrame.id, gamePreviewButtonFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }
}