package com.quirkyalarm.screens.nextGen.setting.otheroption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.databinding.FragmentNgSnoozeBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for managing snooze options in the NgSnoozeFragment UI.
 */
@AndroidEntryPoint
class NgSnoozeFragment : Fragment() {

    // A data binding reference for the NgSnoozeFragment's layout.
    private lateinit var ngSnoozeFragment: FragmentNgSnoozeBinding

    /**
     * Inflates and initializes the UI for the NgSnoozeFragment.
     *
     * @param inflater The LayoutInflater object used to inflate views.
     * @param container The parent view that this fragment's UI should be attached to.
     * @param savedInstanceState A Bundle containing previously saved state.
     * @return The root View of the NgSnoozeFragment's layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        ngSnoozeFragment = FragmentNgSnoozeBinding.inflate(inflater, container, false)
        return ngSnoozeFragment.root
    }

    /**
     * Called when the fragment's view has been created. Initializes the adapter for the NgSnoozeFragment.
     *
     * @param view The root view of the fragment's layout.
     * @param savedInstanceState A Bundle containing previously saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter()
    }

    /**
     * Initializes the adapter for managing snooze options in the NgSnoozeFragment.
     */
    private fun initAdapter() {
        // Set up the layout manager for the snooze options RecyclerView.
        ngSnoozeFragment.snoozeRecyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        // Set the adapter for the snooze options RecyclerView.
        ngSnoozeFragment.snoozeRecyclerView.adapter = NgSnoozeAdapter()
    }
}