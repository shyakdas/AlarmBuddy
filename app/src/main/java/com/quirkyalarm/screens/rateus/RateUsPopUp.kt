package com.quirkyalarm.screens.rateus

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.screens.alarmsettings.viewmodel.AlarmSettingViewModel
import com.quirkyalarm.screens.addlabel.AddLabelDialog
import com.quirkyalarm.utils.QuirkyAlarmUtils
import kotlinx.android.synthetic.main.dialog_rate_us.*

open class RateUsPopUp : AddLabelDialog() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_rate_us, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        initView()
    }

    override fun onResume() {
        super.onResume()
        isToDismissPopup()
    }

    override fun initView() {
        rate_application.setOnClickListener(this)
    }

    override fun initLabel() {
        // No Need
    }

    override fun newInstance(viewModel: AlarmSettingViewModel, updateAlarmText:String): RateUsPopUp {
        val frag = RateUsPopUp()
        alarmSettingViewModel = viewModel
        return frag
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.rate_application -> context?.let {
                QuirkyAlarmUtils.getInstance().setUserRated(context!!, true)
                QuirkyAlarmUtils.getInstance().navigateToPlayStore(it)
            }
        }
    }

    private fun isToDismissPopup() {
        if (QuirkyAlarmUtils.getInstance().isUserRated(context as Context)) {
            dismiss()
        }
    }
}