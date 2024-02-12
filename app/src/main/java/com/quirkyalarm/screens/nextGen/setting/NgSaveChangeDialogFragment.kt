package com.quirkyalarm.screens.nextGen.setting

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.databinding.FragmentNgSaveChangeBinding
import com.quirkyalarm.screens.nextGen.base.NgBaseBottomSheetFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NgSaveChangeDialogFragment : NgBaseBottomSheetFragment() {

    private lateinit var ngSaveChangeDialogFragment: FragmentNgSaveChangeBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        ngSaveChangeDialogFragment = FragmentNgSaveChangeBinding.inflate(inflater, container, false)
        return ngSaveChangeDialogFragment.root
    }
}