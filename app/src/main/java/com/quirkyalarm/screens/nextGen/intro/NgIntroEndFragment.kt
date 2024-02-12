package com.quirkyalarm.screens.nextGen.intro

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.quirkyalarm.R
import com.quirkyalarm.databinding.FragmentNgIntroEndBinding
import com.quirkyalarm.screens.nextGen.home.NgHomeActivity
import com.quirkyalarm.screens.nextGen.intro.viewmodel.NgIntroViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment displayed at the end of the NgIntro flow.
 * Implements View.OnClickListener to handle click events.
 * Uses the AndroidEntryPoint annotation for dependency injection.
 */
@AndroidEntryPoint
class NgIntroEndFragment : Fragment(), View.OnClickListener {

    // Binding instance for the layout of the 'NgIntroEndFragment'.
    private lateinit var fragmentNgIntroEndBinding: FragmentNgIntroEndBinding
    // ViewModel instance for the NgIntro flow.
    private val ngIntroViewModel: NgIntroViewModel by viewModels()

    /**
     * Inflates the layout for the 'NgIntroEndFragment' and returns the root view.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to, or null.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The root View of the inflated layout for the 'NgIntroEndFragment'.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        fragmentNgIntroEndBinding = FragmentNgIntroEndBinding.inflate(inflater, container, false)
        return fragmentNgIntroEndBinding.root
    }

    /**
     * Called when the view is created in the 'NgIntroEndFragment'. Initializes listeners and performs any necessary setup.
     *
     * @param view The root View of the 'NgIntroEndFragment' layout.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    /**
     * Initializes the necessary listeners for UI interactions in the 'NgIntroEndFragment'.
     * Binds click listeners to the "Previous" and "Next" buttons.
     */
    private fun initListener() {
        fragmentNgIntroEndBinding.endPrevButton.setOnClickListener(this)
        fragmentNgIntroEndBinding.endNextButton.setOnClickListener(this)
    }

    /**
     * Handles click events for various views in the 'NgIntroEndFragment'.
     *
     * @param view The clicked View object.
     */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.endPrevButton -> {
                openFindCulpritFragment()
            }

            R.id.endNextButton -> {
                openHomeFragment()
            }
        }
    }

    /**
     * Navigates back to the previous fragment in the back stack.
     * This effectively opens the previous fragment, which in this case is the 'NgIntroFindCulpritFragment'.
     */
    private fun openFindCulpritFragment() {
        parentFragmentManager.popBackStack()
    }

    /**
     * Opens the home screen by updating the first-time user value and starting the 'NgHomeActivity'.
     */
    private fun openHomeFragment() {
        ngIntroViewModel.updateFirstTimeUserValue(false)
        val intent = Intent(requireContext(), NgHomeActivity::class.java)
        startActivity(intent)
    }
}