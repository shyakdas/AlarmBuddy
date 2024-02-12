package com.quirkyalarm.screens.nextGen.setting.otheroption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgOtherOptionBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for handling other options in the NgOtherOptionFragment UI.
 */
@AndroidEntryPoint
class NgOtherOptionFragment : Fragment() {

    // A data binding reference for the NgOtherOptionFragment's layout.
    private lateinit var otherOptionBindingFragment: FragmentNgOtherOptionBinding

    /**
     * Called when the fragment's view is being created. Initializes and inflates the layout for the 'NgOtherOptionFragment'.
     *
     * @param inflater The LayoutInflater object that can be used to inflate views.
     * @param container If non-null, this is the parent view that the fragment's UI will be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return The root view of the inflated layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        otherOptionBindingFragment =
            FragmentNgOtherOptionBinding.inflate(inflater, container, false)
        return otherOptionBindingFragment.root
    }

    /**
     * Called when the fragment's view has been created. Initializes various fragments within the UI.
     *
     * @param view The root view of the fragment's layout.
     * @param savedInstanceState A Bundle containing previously saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Initialize the volume fragment.
        initVolumeFragment()
        // Initialize the repeat fragment.
        initRepeatFragment()
        // Initialize the snooze fragment.
        initSnoozeFragment()
        // Initialize the label fragment.
        initLabelFragment()
    }

    /**
     * Initializes the NgVolumeFragment and replaces the corresponding fragment container.
     */
    private fun initVolumeFragment() {
        // Create an instance of the 'NgVolumeFragment'
        val volumeFragment = NgVolumeFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgVolumeFragment'
        fragmentTransaction.replace(otherOptionBindingFragment.volumeFrame.id, volumeFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes the NgRepeatFragment and replaces the corresponding fragment container.
     */
    private fun initRepeatFragment() {
        // Create an instance of the 'NgRepeatFragment'
        val repeatFragment = NgRepeatFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgRepeatFragment'
        fragmentTransaction.replace(otherOptionBindingFragment.repeatFrame.id, repeatFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes the NgSnoozeFragment and replaces the corresponding fragment container.
     */
    private fun initSnoozeFragment() {
        // Create an instance of the 'NgSnoozeFragment'
        val snoozeFragment = NgSnoozeFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgSnoozeFragment'
        fragmentTransaction.replace(otherOptionBindingFragment.snoozeFrame.id, snoozeFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes the NgLabelFragment and replaces the corresponding fragment container.
     */
    private fun initLabelFragment() {
        // Create an instance of the 'NgLabelFragment'
        val labelFragment = NgLabelFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgLabelFragment'
        fragmentTransaction.replace(otherOptionBindingFragment.alarmLabelFrame.id, labelFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }
}