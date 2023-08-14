package com.quirkyalarm.screens.nextGen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgSaveAlarmBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NgSaveAlarmFragment : Fragment() {

    // Binding instance for the fragment's layout.
    private lateinit var saveAlarmBindingFragment: FragmentNgSaveAlarmBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        saveAlarmBindingFragment = FragmentNgSaveAlarmBinding.inflate(inflater, container, false)
        return saveAlarmBindingFragment.root
    }
}