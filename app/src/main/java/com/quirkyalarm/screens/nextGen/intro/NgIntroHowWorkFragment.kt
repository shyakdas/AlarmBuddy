package com.quirkyalarm.screens.nextGen.intro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.R
import com.quirkyalarm.databinding.FragmentNgIntroHowWorkBinding

/**
 * Fragment that explains how the app works in the NgIntro flow.
 * Implements View.OnClickListener to handle click events.
 */
class NgIntroHowWorkFragment : Fragment(), View.OnClickListener {

    // Binding instance for the layout of the 'NgIntroHowWorkFragment'
    private lateinit var fragmentNgIntroHowWorkBinding: FragmentNgIntroHowWorkBinding

    /**
     * Inflates the layout for the 'NgIntroHowWorkFragment' and returns the root view.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to, or null.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The root View of the inflated layout for the 'NgIntroHowWorkFragment'.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        fragmentNgIntroHowWorkBinding = FragmentNgIntroHowWorkBinding.inflate(inflater, container, false)
        return fragmentNgIntroHowWorkBinding.root
    }

    /**
     * Called when the view is created in the 'NgIntroHowWorkFragment'. Initializes listeners and performs any necessary setup.
     *
     * @param view The root View of the 'NgIntroHowWorkFragment' layout.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    /**
     * Initializes the necessary listeners for UI interactions in the 'NgIntroHowWorkFragment'.
     * Binds click listeners to the "Next" and "Previous" buttons.
     */
    private fun initListener() {
        fragmentNgIntroHowWorkBinding.howNextButton.setOnClickListener(this)
        fragmentNgIntroHowWorkBinding.howPrevButton.setOnClickListener(this)
    }

    /**
     * Handles click events for various views in the 'NgIntroHowWorkFragment'.
     *
     * @param view The clicked View object.
     */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.howNextButton -> {
                openFindCulpritFragment()
            }

            R.id.howPrevButton -> {
                openWelcomeFragment()
            }
        }
    }

    /**
     * Navigates back to the previous fragment in the back stack.
     * This effectively opens the previous fragment, which in this case is the 'NgIntroWelcomeFragment'.
     */
    private fun openWelcomeFragment() {
        parentFragmentManager.popBackStack()
    }

    /**
     * Opens the 'NgIntroFindCulpritFragment' by replacing the current fragment with it.
     * Adds the transaction to the back stack to allow navigation back.
     */
    private fun openFindCulpritFragment() {
        // Create an instance of the 'NgIntroFindCulpritFragment'
        val findCulpritFragment = NgIntroFindCulpritFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgIntroFindCulpritFragment'
        fragmentTransaction.replace(fragmentNgIntroHowWorkBinding.howWorkFragment.id, findCulpritFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }
}