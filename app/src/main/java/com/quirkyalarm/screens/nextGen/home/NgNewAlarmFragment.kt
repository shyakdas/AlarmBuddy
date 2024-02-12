package com.quirkyalarm.screens.nextGen.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.R
import com.quirkyalarm.databinding.FragmentNgNewAlarmBinding
import com.quirkyalarm.screens.nextGen.setting.NgSettingFragment
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for creating a new alarm in the NgNewAlarmFragment UI.
 * Implements the View.OnClickListener interface.
 */
@AndroidEntryPoint
class NgNewAlarmFragment : Fragment(), View.OnClickListener {

    // Binding instance for the fragment's layout.
    private lateinit var newAlarmFragmentBinding: FragmentNgNewAlarmBinding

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
        newAlarmFragmentBinding = FragmentNgNewAlarmBinding.inflate(inflater, container, false)
        return newAlarmFragmentBinding.root
    }

    /**
     * Called when the view is created. This function is responsible for initializing the UI and setting up listeners.
     * It invokes the 'initListener()' function to set a click listener for UI elements.
     *
     * @param view The created view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    /**
     * Initializes listeners for UI elements. In this case, it sets a click listener for the 'newAlarmView'
     * from the 'newAlarmFragmentBinding', which invokes the 'onClick()' function when the view is clicked.
     */
    private fun initListener() {
        newAlarmFragmentBinding.newAlarmView.setOnClickListener(this)
    }

    /**
     * Handles click events for various views. In this case, it responds to clicks on the 'newAlarmView'.
     * When the 'newAlarmView' is clicked, this function opens the 'NgSettingFragment' by invoking the
     * 'openSettingFragment()' function.
     *
     * @param view The view that was clicked.
     */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.newAlarmView -> {
                openSettingFragment()
            }
        }
    }

    /**
     * Opens the 'NgSettingFragment' by replacing the current fragment in the 'alarmBuddyFrame' container.
     * This function initializes a fragment transaction, replaces the current fragment with the 'NgSettingFragment',
     * adds the transaction to the back stack for navigation, and commits the transaction.
     */
    private fun openSettingFragment(){
        // Create an instance of the 'NgSettingFragment'
        val settingFragment = NgSettingFragment()
        // Get the 'Child FragmentManager' to manage fragments
        val fragmentManager = requireActivity().supportFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgPrivacyPolicy'
        fragmentTransaction.replace(R.id.alarmBuddyFrame, settingFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }
}