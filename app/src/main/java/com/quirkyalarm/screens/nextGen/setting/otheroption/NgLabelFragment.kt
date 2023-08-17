package com.quirkyalarm.screens.nextGen.setting.otheroption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgLabelBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for displaying a label in the NgLabelFragment UI.
 */
@AndroidEntryPoint
class NgLabelFragment : Fragment() {

    // A data binding reference for the NgLabelFragment's layout.
    private lateinit var ngLabelFragment: FragmentNgLabelBinding

    /**
     * Inflates and initializes the UI for the NgLabelFragment.
     *
     * @param inflater The LayoutInflater object used to inflate views.
     * @param container The parent view that this fragment's UI should be attached to.
     * @param savedInstanceState A Bundle containing previously saved state.
     * @return The root View of the NgLabelFragment's layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        // Inflate the layout using the provided inflater and associate it with the NgLabelFragment's binding object.
        ngLabelFragment = FragmentNgLabelBinding.inflate(inflater, container, false)
        // Return the root View of the inflated layout.
        return ngLabelFragment.root
    }
}