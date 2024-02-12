package com.quirkyalarm.screens.nextGen.setting.gameoption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.databinding.FragmentNgChooseBuddyBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for choosing a buddy in the NgChooseBuddyFragment UI.
 */
@AndroidEntryPoint
class NgChooseBuddyFragment : Fragment() {

    // Late-initialized variable to hold the binding object for the Choose Buddy fragment's layout.
    private lateinit var chooseBuddyBindingFragment : FragmentNgChooseBuddyBinding

    /**
     * Called when the fragment's view is being created. Inflates the layout for the Choose Buddy
     * feature and returns the root view.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a
     *                           previous saved state.
     * @return The root View of the inflated layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        chooseBuddyBindingFragment = FragmentNgChooseBuddyBinding.inflate(inflater, container, false)
        return chooseBuddyBindingFragment.root
    }

    /**
     * Called when the view has been created. Initializes the Choose Buddy feature's adapter and
     * performs necessary setup after the view is created.
     *
     * @param view The created view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a
     *                           previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter()
    }

    /**
     * Initializes the RecyclerView adapter and layout manager for the Choose Buddy feature.
     * Configures a horizontal LinearLayoutManager and sets the adapter to NgChooseBuddyAdapter.
     */
    private fun initAdapter(){
        chooseBuddyBindingFragment.chooseBuddyRecyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        chooseBuddyBindingFragment.chooseBuddyRecyclerView.adapter = NgChooseBuddyAdapter()
    }
}