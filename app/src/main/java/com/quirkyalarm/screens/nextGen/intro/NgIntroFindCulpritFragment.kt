package com.quirkyalarm.screens.nextGen.intro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.R
import com.quirkyalarm.databinding.FragmentNgIntroFindCulpritBinding

class NgIntroFindCulpritFragment : Fragment(), View.OnClickListener {

    // Binding instance for the layout of the 'NgIntroFindCulpritFragment'.
    private lateinit var fragmentNgIntroFindCulpritBinding: FragmentNgIntroFindCulpritBinding

    /**
     * Inflates the layout for the 'NgIntroFindCulpritFragment' and returns the root view.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to, or null.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The root View of the inflated layout for the 'NgIntroFindCulpritFragment'.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        fragmentNgIntroFindCulpritBinding = FragmentNgIntroFindCulpritBinding.inflate(inflater, container, false)
        return fragmentNgIntroFindCulpritBinding.root
    }

    /**
     * Called when the view is created in the 'NgIntroFindCulpritFragment'. Initializes listeners and performs any necessary setup.
     *
     * @param view The root View of the 'NgIntroFindCulpritFragment' layout.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    /**
     * Initializes the necessary listeners for UI interactions in the 'NgIntroFindCulpritFragment'.
     * Binds click listeners to the "Next" and "Previous" buttons.
     */
    private fun initListener() {
        fragmentNgIntroFindCulpritBinding.culpritNextButton.setOnClickListener(this)
        fragmentNgIntroFindCulpritBinding.culpritPrevButton.setOnClickListener(this)
    }

    /**
     * Initializes the necessary listeners for UI interactions in the 'NgIntroFindCulpritFragment'.
     * Binds click listeners to the "Next" and "Previous" buttons.
     */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.culpritNextButton -> {
                openIntroEndFragment()
            }

            R.id.culpritPrevButton -> {
                openIntroHowWorkFragment()
            }
        }
    }

    /**
     * Opens the 'NgIntroEndFragment' by replacing the current fragment with it.
     * Adds the transaction to the back stack to allow navigation back.
     */
    private fun openIntroEndFragment() {
        // Create an instance of the 'NgIntroEndFragment'
        val introEndFragment = NgIntroEndFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgIntroEndFragment'
        fragmentTransaction.replace(fragmentNgIntroFindCulpritBinding.introEndFragment.id, introEndFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Navigates back to the previous fragment in the back stack.
     * This effectively opens the previous fragment, which in this case is the 'NgIntroHowWorkFragment'.
     */
    private fun openIntroHowWorkFragment() {
       parentFragmentManager.popBackStack()
    }
}