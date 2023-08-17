package com.quirkyalarm.screens.nextGen.setting.gameoption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.databinding.FragmentNgPickGameBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for picking a game in the NgPickGameFragment UI.
 */
@AndroidEntryPoint
class NgPickGameFragment : Fragment() {

    //  Late-initialized variable to hold the binding object for the Pick Game fragment's layout.
    private lateinit var pickGameBindingFragment: FragmentNgPickGameBinding

    /**
     * Called when the fragment's view is being created. Inflates the layout for the Pick Your Game feature and returns the root view.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The root View of the inflated layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        pickGameBindingFragment = FragmentNgPickGameBinding.inflate(inflater, container, false)
        return pickGameBindingFragment.root
    }

    /**
     * Called when the view has been created. Initializes the RecyclerView adapter and layout manager for the Pick Your Game feature.
     *
     * @param view The created view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter()
    }

    /**
     * Initializes the RecyclerView adapter and layout manager for the Pick Your Game feature.
     * Configures a horizontal LinearLayoutManager and sets the adapter to NgPickGameAdapter.
     */
    private fun initAdapter() {
        pickGameBindingFragment.pickGameRecyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        pickGameBindingFragment.pickGameRecyclerView.adapter = NgPickGameAdapter()
    }
}