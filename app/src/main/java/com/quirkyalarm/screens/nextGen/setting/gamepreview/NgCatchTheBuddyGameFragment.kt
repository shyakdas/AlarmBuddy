package com.quirkyalarm.screens.nextGen.setting.gamepreview

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentCatchTheBuddyBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NgCatchTheBuddyGameFragment : Fragment() {

    // Declare a late init variable to hold the binding for the fragment's layout
    private lateinit var catchTheBuddyBinding: FragmentCatchTheBuddyBinding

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
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        catchTheBuddyBinding = FragmentCatchTheBuddyBinding.inflate(inflater, container, false)
        return catchTheBuddyBinding.root
    }
}