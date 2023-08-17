package com.quirkyalarm.screens.nextGen.setting

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirkyalarm.databinding.FragmentNgSettingBinding
import com.quirkyalarm.screens.nextGen.setting.alarmtime.NgAlarmTimeFragment
import com.quirkyalarm.screens.nextGen.setting.gameoption.NgGameOptionFragment
import com.quirkyalarm.screens.nextGen.setting.otheroption.NgOtherOptionFragment
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for managing settings in the NgSettingFragment UI.
 */
@AndroidEntryPoint
class NgSettingFragment : Fragment() {

    // Binding instance for the fragment's layout.
    private lateinit var settingBinding: FragmentNgSettingBinding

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
        settingBinding = FragmentNgSettingBinding.inflate(inflater, container, false)
        return settingBinding.root
    }

    /**
     * Called when the view is created. Initializes the necessary fragments.
     *
     * @param view The root view of the fragment.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initFragment()
    }

    /**
     * Initializes all the required fragments.
     */
    private fun initFragment() {
        initAlarmTimeFragment()
        initGameOptionFragment()
        initOtherOptionFragment()
        initSaveAlarmFragment()
    }

    /**
     * Initializes and displays the 'NgAlarmTimeFragment'.
     */
    private fun initAlarmTimeFragment() {
        // Create an instance of the 'NgEmptyFragment'
        val alarmTimeFragment = NgAlarmTimeFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgEmptyFragment'
        fragmentTransaction.replace(settingBinding.alarmTimeFrame.id, alarmTimeFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes and displays the 'NgGameOptionFragment'.
     */
    private fun initGameOptionFragment() {
        // Create an instance of the 'NgGameOptionFragment'
        val gameOptionFragment = NgGameOptionFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgEmptyFragment'
        fragmentTransaction.replace(settingBinding.gameOptionFrame.id, gameOptionFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes and displays the 'NgEmptyFragment'.
     */
    private fun initOtherOptionFragment() {
        // Create an instance of the 'NgOtherOptionFragment'
        val otherOptionFragment = NgOtherOptionFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgEmptyFragment'
        fragmentTransaction.replace(settingBinding.otherOptionFrame.id, otherOptionFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }

    /**
     * Initializes and displays the 'NgSaveAlarmFragment'.
     */
    private fun initSaveAlarmFragment() {
        // Create an instance of the 'NgSaveAlarmFragment'
        val saveAlarmFragment = NgSaveAlarmFragment()
        // Get the 'FragmentManager' to manage fragments
        val fragmentManager = childFragmentManager
        // Start a transaction to replace the fragment
        val fragmentTransaction = fragmentManager.beginTransaction()
        // Replace the existing fragment with the 'NgEmptyFragment'
        fragmentTransaction.replace(settingBinding.saveAlarmFrame.id, saveAlarmFragment)
        // Add the transaction to the back stack, allowing user to navigate back
        fragmentTransaction.addToBackStack(null)
        // Commit the transaction to apply changes
        fragmentTransaction.commit()
    }
}