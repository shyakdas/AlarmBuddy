package com.quirkyalarm.screens.nextGen.setting.alarmtime

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgAlarmTimeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NgAlarmTimeFragment : Fragment() {

    // Binding instance for the fragment's layout.
    private lateinit var alarmTimeBinding : FragmentNgAlarmTimeBinding

    /**
     * Called when the fragment's view is being created. Initializes and inflates the layout for the 'NgAlarmTimeFragment'.
     *
     * @param inflater The LayoutInflater object that can be used to inflate views.
     * @param container If non-null, this is the parent view that the fragment's UI will be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return The root view of the inflated layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        alarmTimeBinding = FragmentNgAlarmTimeBinding.inflate(inflater, container, false)
        return alarmTimeBinding.root
    }
}