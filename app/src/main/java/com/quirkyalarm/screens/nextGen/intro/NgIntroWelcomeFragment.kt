package com.quirkyalarm.screens.nextGen.intro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.R
import com.quirkyalarm.databinding.FragmentNgIntroWelcomeBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment for the welcome screen of the NgIntro flow.
 * Uses the AndroidEntryPoint annotation for dependency injection.
 */
@AndroidEntryPoint
class NgIntroWelcomeFragment : Fragment(), View.OnClickListener {

    // Binding instance for the layout of the welcome fragment.
    private lateinit var introWelcomeBinding: FragmentNgIntroWelcomeBinding

    /**
     * Inflates the layout for the welcome fragment and returns the root view.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to, or null.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The root View of the inflated layout for the welcome fragment.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        introWelcomeBinding = FragmentNgIntroWelcomeBinding.inflate(inflater, container, false)
        return introWelcomeBinding.root
    }

    /**
     * Called when the fragment's view is created. Initializes listeners and performs any necessary setup.
     *
     * @param view The root View of the fragment's layout.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    /**
     * Initializes the necessary listeners for UI interactions in the fragment.
     * Binds the click listener to the "Next" button.
     */
    private fun initListener() {
        introWelcomeBinding.welcomeNextButton.setOnClickListener(this)
    }

    /**
     * Handles click events for various views in the fragment.
     *
     * @param view The clicked View object.
     */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.welcomeNextButton -> openHowToWorkFragment()
        }
    }

    /**
     * Opens the 'NgIntroHowWorkFragment' by replacing the current fragment with it.
     * Adds the transaction to the back stack to allow navigation back.
     */
    private fun openHowToWorkFragment() {
        // Create an instance of the 'NgIntroHowWorkFragment'
        val introHowToWorkFragment = NgIntroHowWorkFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgIntroHowWorkFragment'
        fragmentTransaction.replace(introWelcomeBinding.welcomeFragment.id, introHowToWorkFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }
}