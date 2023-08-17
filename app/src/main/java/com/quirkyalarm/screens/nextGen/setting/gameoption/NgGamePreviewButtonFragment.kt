package com.quirkyalarm.screens.nextGen.setting.gameoption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgPreviewButtonBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for displaying a game preview button in the NgGamePreviewButtonFragment UI.
 */
@AndroidEntryPoint
class NgGamePreviewButtonFragment : Fragment() {

    // Late-initialized variable to hold the binding object for the Choose Buddy fragment's layout.
    private lateinit var gamePreviewButtonFragment: FragmentNgPreviewButtonBinding

    /**
     * Called when the fragment's view is being created. Inflates the layout for the game preview button
     * feature and returns the root view.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The root View of the inflated layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        gamePreviewButtonFragment = FragmentNgPreviewButtonBinding.inflate(inflater, container, false)
        return gamePreviewButtonFragment.root
    }
}