package com.quirkyalarm.screens.nextGen.setting.otheroption

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.R
import com.quirkyalarm.databinding.FragmentNgLabelBinding
import com.quirkyalarm.screens.nextGen.setting.label.NgLabelDialogFragment
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for displaying a label in the NgLabelFragment UI.
 */
@AndroidEntryPoint
class NgLabelFragment : Fragment(), View.OnClickListener {

    // A data binding reference for the NgLabelFragment's layout.
    private lateinit var ngLabelFragment: FragmentNgLabelBinding

    /**
     * Inflates and initializes the UI for the NgLabelFragment.
     *
     * @param inflater The LayoutInflater object used to inflate views.
     * @param container The parent view that this fragment's UI should be attached to.
     * @param savedInstanceState A Bundle containing previously saved state.
     * @return The root View of the NgLabelFragment's layout.
     */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        // Inflate the layout using the provided inflater and associate it with the NgLabelFragment's binding object.
        ngLabelFragment = FragmentNgLabelBinding.inflate(inflater, container, false)
        // Return the root View of the inflated layout.
        return ngLabelFragment.root
    }

    /**
     * Called when the fragment's view has been created.
     * This function is invoked after the fragment's view has been created and is
     * ready to be displayed. It calls the 'initListener()' function to set up
     * the necessary click listener for the 'ngLabelFragment'.
     *
     * @param view The root view of the fragment.
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     * from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    /**
     * Initializes a listener for a specific view.
     * This function sets up a click listener for the 'labelText' view within the
     * 'ngLabelFragment'. When the 'labelText' view is clicked, the associated
     * 'onClick()' function will be triggered.
     */
    private fun initListener(){
        ngLabelFragment.labelText.setOnClickListener(this)
    }

    /**
     * Handles the click event for various views.
     * This function is called when a view is clicked and performs different actions
     * based on the ID of the clicked view. In this case, it specifically responds
     * to clicks on the 'labelText' view, opening the label dialog through the
     * 'openLabelDialog()' function.
     *
     * @param view The clicked view that triggered the event.
     */
    override fun onClick(view: View?) {
        when(view?.id){
            R.id.labelText -> {
                openLabelDialog()
            }
        }
    }

    /**
     * Opens a dialog to display the 'NgLabelDialogFragment'.
     * This function creates an instance of the 'NgLabelDialogFragment' and displays it
     * as a dialog using the child fragment manager. This allows users to interact
     * with label-related functionality in a separate dialog window.
     */
    private fun openLabelDialog() {
        // Create an instance of the 'NgLabelDialogFragment'
        val labelDialog = NgLabelDialogFragment()
        // Show the fragment as a dialog using the support fragment manager
        labelDialog.show(childFragmentManager, labelDialog.tag)
    }
}