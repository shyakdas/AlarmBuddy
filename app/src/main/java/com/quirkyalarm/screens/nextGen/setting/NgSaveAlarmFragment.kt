package com.quirkyalarm.screens.nextGen.setting

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgSaveAlarmBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for managing saving alarm options in the NgSaveAlarmFragment UI.
 */
@AndroidEntryPoint
class NgSaveAlarmFragment : Fragment() {

    // Binding instance for the fragment's layout.
    private lateinit var saveAlarmBindingFragment: FragmentNgSaveAlarmBinding

    /**
     * Called when the fragment's view is being created. Inflates the layout for the Save Alarm feature and returns the root view.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a
     *                           previous saved state.
     * @return The root View of the inflated layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        saveAlarmBindingFragment = FragmentNgSaveAlarmBinding.inflate(inflater, container, false)
        return saveAlarmBindingFragment.root
    }
}