package com.quirkyalarm.screens.nextGen.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.databinding.FragmentNgAlarmBinding
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.model.AlarmData
import dagger.hilt.android.AndroidEntryPoint

/**
 * A Fragment class for managing alarms in the NgAlarmFragment UI.
 * Implements the AlarmListener interface.
 */
@AndroidEntryPoint
class NgAlarmFragment : Fragment(), AlarmListener {

    // Binding instance for the fragment's layout.
    private lateinit var alarmFragmentBinding: FragmentNgAlarmBinding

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

    /**
     * Called when the view is created. This function is responsible for initializing the UI and data related to the alarm list.
     * It invokes the 'initAlarmList()' function to set up the alarm list.
     *
     * @param view The created view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAlarmList()
    }

    /**
     * Initializes the alarm list UI and sets up the RecyclerView for displaying alarms.
     * It configures the layout manager and adapter for the alarm list RecyclerView.
     */
    private fun initAlarmList() {
        alarmFragmentBinding.alarmListRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        alarmFragmentBinding.alarmListRecyclerView.adapter = NgAlarmAdapter(alarmListener = this)
    }

    /**
     * Callback function triggered when the status of an alarm is toggled.
     *
     * @param alarmModel The AlarmData model representing the alarm.
     * @param alarmStatus The new status of the alarm (true if enabled, false if disabled).
     */
    override fun onAlarmToggle(alarmModel: AlarmData, alarmStatus: Boolean) {

    }

    /**
     * Callback function triggered when an alarm item is clicked.
     *
     * @param position The position of the clicked alarm item in the list.
     * @param hour The hour value of the clicked alarm.
     * @param mins The minute value of the clicked alarm.
     */
    override fun onAlarmItemClick(position: Int, hour: Int, mins: Int) {
    }
}