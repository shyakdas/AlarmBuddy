package com.quirkyalarm.notification

import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.v4.app.FragmentTransaction
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.theme.ThemeViewModel
import kotlinx.android.synthetic.main.fragment_notification_option.*

class NotificationOptionFragment : BaseFragment(), View.OnClickListener {
    private lateinit var fragmentManager: FragmentTransaction
    private lateinit var notificationStatusFragment: NotificationStatusFragment
    private lateinit var themeViewModel: ThemeViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_notification_option, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initHomeViewModel()
    }

    private fun initHomeViewModel() {
        themeViewModel =
            activity?.let { ViewModelProviders.of(it).get(ThemeViewModel::class.java) }!!
    }

    private fun initView() {
        turn_off_layout.setOnClickListener(this)
        snooze_layout.setOnClickListener(this)
        notificationStatusFragment = NotificationStatusFragment()
    }

    private fun navigateToOffAlarm() {
        themeViewModel.setTurnOffAlarm(true)
        fragmentManager = childFragmentManager.beginTransaction()
        fragmentManager.replace(R.id.notification_status, notificationStatusFragment)
        fragmentManager.commitAllowingStateLoss()
    }

    private fun navigateToSnoozeAlarm() {
        themeViewModel.setSnoozeAlarm(true)
        fragmentManager = childFragmentManager.beginTransaction()
        fragmentManager.replace(R.id.notification_status, notificationStatusFragment)
        fragmentManager.commitAllowingStateLoss()
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.turn_off_layout -> navigateToOffAlarm()

            R.id.snooze_layout -> navigateToSnoozeAlarm()
        }
    }
}