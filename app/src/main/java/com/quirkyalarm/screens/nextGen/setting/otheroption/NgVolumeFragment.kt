package com.quirkyalarm.screens.nextGen.setting.otheroption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgVolumeBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for managing volume options in the NgVolumeFragment UI.
 */
@AndroidEntryPoint
class NgVolumeFragment : Fragment() {

    // A data binding reference for the NgVolumeFragment's layout.
    private lateinit var volumeFragment: FragmentNgVolumeBinding

    /**
     * Inflates and initializes the UI for the NgVolumeFragment.
     *
     * @param inflater The LayoutInflater object used to inflate views.
     * @param container The parent view that this fragment's UI should be attached to.
     * @param savedInstanceState A Bundle containing previously saved state.
     * @return The root View of the NgVolumeFragment's layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        volumeFragment = FragmentNgVolumeBinding.inflate(inflater, container, false)
        return volumeFragment.root
    }
}