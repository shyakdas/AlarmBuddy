package com.quirkyalarm.screens.nextGen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgGameOptionBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NgGameOptionFragment : Fragment() {

    // Binding instance for the fragment's layout.
    private lateinit var gameOptionBindingFragment : FragmentNgGameOptionBinding

    /**
     * Called when the fragment's view is being created. Initializes and inflates the layout for the 'NgGameOptionFragment'.
     *
     * @param inflater The LayoutInflater object that can be used to inflate views.
     * @param container If non-null, this is the parent view that the fragment's UI will be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return The root view of the inflated layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        gameOptionBindingFragment = FragmentNgGameOptionBinding.inflate(inflater, container, false)
        return gameOptionBindingFragment.root
    }
}