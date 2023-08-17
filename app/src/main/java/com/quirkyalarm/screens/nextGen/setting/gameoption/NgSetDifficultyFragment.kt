package com.quirkyalarm.screens.nextGen.setting.gameoption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.databinding.FragmentNgSetDifficultyBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for setting game difficulty in the NgSetDifficultyFragment UI.
 */
@AndroidEntryPoint
class NgSetDifficultyFragment : Fragment() {

    // Late-initialized variable to hold the binding object for the Set Difficulty fragment's layout.
    private lateinit var setDifficultyBindingFragment: FragmentNgSetDifficultyBinding

    /**
     * Called when the view has been created. Initializes the RecyclerView adapter and layout manager for the Set Difficulty feature.
     * @param view The created view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        setDifficultyBindingFragment =
            FragmentNgSetDifficultyBinding.inflate(inflater, container, false)
        return setDifficultyBindingFragment.root
    }

    /**
     * Called when the view has been created. Initializes the RecyclerView adapter and layout manager for the Set Difficulty feature.
     * @param view The created view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter()
    }

    /**
     * Initializes the RecyclerView adapter and layout manager for the Set Difficulty feature.
     * Configures a horizontal LinearLayoutManager and sets the adapter to NgSetDifficultyAdapter.
     */
    private fun initAdapter() {
        setDifficultyBindingFragment.difficultyRecyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        setDifficultyBindingFragment.difficultyRecyclerView.adapter = NgSetDifficultyAdapter()
    }
}