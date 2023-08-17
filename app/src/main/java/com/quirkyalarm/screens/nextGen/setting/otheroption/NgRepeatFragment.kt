package com.quirkyalarm.screens.nextGen.setting.otheroption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.databinding.FragmentNgRepeatBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for managing repeat options in the NgRepeatFragment UI.
 */
@AndroidEntryPoint
class NgRepeatFragment : Fragment() {

    // A data binding reference for the NgRepeatFragment's layout.
    private lateinit var ngRepeatFragment: FragmentNgRepeatBinding

    /**
     * Inflates and initializes the UI for the NgRepeatFragment.
     *
     * @param inflater The LayoutInflater object used to inflate views.
     * @param container The parent view that this fragment's UI should be attached to.
     * @param savedInstanceState A Bundle containing previously saved state.
     * @return The root View of the NgRepeatFragment's layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        // Inflate the layout using the provided inflater and associate it with the NgRepeatFragment's binding object.
        ngRepeatFragment = FragmentNgRepeatBinding.inflate(inflater, container, false)
        // Return the root View of the inflated layout.
        return ngRepeatFragment.root
    }

    /**
     * Called when the fragment's view has been created. Initializes the adapter for the NgRepeatFragment.
     *
     * @param view The root view of the fragment's layout.
     * @param savedInstanceState A Bundle containing previously saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Initialize the adapter for the NgRepeatFragment.
        initAdapter()
    }

    /**
     * Initializes the adapter for managing repeat days in the NgRepeatFragment.
     */
    private fun initAdapter() {
        // Set up the layout manager for the repeat days RecyclerView.
        ngRepeatFragment.repeatDaysRecyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        // Set the adapter for the repeat days RecyclerView.
        ngRepeatFragment.repeatDaysRecyclerView.adapter = NgRepeatAdapter()
    }
}