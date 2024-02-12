package com.quirkyalarm.screens.nextGen.base

import android.app.Dialog
import android.os.Bundle
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.quirkyalarm.R
import dagger.hilt.android.AndroidEntryPoint

/**
 * Base class for BottomSheetDialogFragments with AndroidEntryPoint annotation.
 * This class is open for extension and implements the View.OnClickListener interface.
 */
@AndroidEntryPoint
open class NgBaseBottomSheetFragment : BottomSheetDialogFragment(), View.OnClickListener {

    /**
     * Creates and returns a bottom sheet dialog instance to be displayed.
     * @param savedInstanceState The saved state of the fragment, containing any previously saved data.
     * @return A BottomSheetDialog instance configured with the given context and theme.
     */
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        BottomSheetDialog(requireContext(), theme)

    /**
     * Returns the theme resource ID to be used for the BottomSheetDialog.
     * @return The resource ID of the theme for the BottomSheetDialog.
     */
    override fun getTheme(): Int {
        return R.style.BottomSheetDialogTheme
    }

    /**
     * // Implement the OnClickListener interface
     */
    override fun onClick(view: View?) {
        // Child will handle
    }
}