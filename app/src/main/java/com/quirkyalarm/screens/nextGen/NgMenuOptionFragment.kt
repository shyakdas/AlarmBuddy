package com.quirkyalarm.screens.nextGen

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.quirkyalarm.R
import com.quirkyalarm.databinding.NgOptionMenuBottomsheetBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NgMenuOptionFragment : BottomSheetDialogFragment() {

    // Binding instance for the fragment's layout.
    private lateinit var menuOptionFragmentBinding : NgOptionMenuBottomsheetBinding

    /**
     * Called to create the view hierarchy associated with the fragment.
     * Initializes the layout using ViewBinding.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container The parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return The View for the fragment's UI.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        // Inflate the layout using ViewBinding
        menuOptionFragmentBinding = NgOptionMenuBottomsheetBinding.inflate(inflater,container, false)
        return menuOptionFragmentBinding.root
    }

    /**
     * Creates and returns a bottom sheet dialog instance to be displayed.
     * @param savedInstanceState The saved state of the fragment, containing any previously saved data.
     * @return A BottomSheetDialog instance configured with the given context and theme.
     */
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog = BottomSheetDialog(requireContext(), theme)

    /**
     * Returns the theme resource ID to be used for the BottomSheetDialog.
     * @return The resource ID of the theme for the BottomSheetDialog.
     */
    override fun getTheme(): Int {
        return R.style.BottomSheetDialogTheme
    }
}