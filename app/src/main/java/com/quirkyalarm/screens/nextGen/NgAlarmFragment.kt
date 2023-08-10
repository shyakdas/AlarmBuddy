package com.quirkyalarm.screens.nextGen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgAlarmBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NgAlarmFragment : Fragment() {

    // Binding instance for the fragment's layout.
    private lateinit var alarmFragmentBinding : FragmentNgAlarmBinding

    /**
     * Called to create the view hierarchy associated with the fragment.
     * Initializes the layout using ViewBinding.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return The View for the fragment's UI, or null.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        // Inflate the layout using ViewBinding
        alarmFragmentBinding = FragmentNgAlarmBinding.inflate(inflater, container, false)
        return alarmFragmentBinding.root
    }
}