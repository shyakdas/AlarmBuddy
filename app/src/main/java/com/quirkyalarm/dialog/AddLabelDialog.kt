package com.quirkyalarm.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.base.BaseDialogHelper
import kotlinx.android.synthetic.main.dialog_add_label.*


class AddLabelDialog : BaseDialogHelper(), View.OnClickListener {

    private lateinit var alarmSettingViewModel: AlarmSettingViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialog_add_label, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
    }

    fun newInstance(viewModel: AlarmSettingViewModel): AddLabelDialog {
        val frag = AddLabelDialog()
        alarmSettingViewModel = viewModel
        return frag
    }

    private fun initView() {
        ok_button.setOnClickListener(this)
        cancel_button.setOnClickListener(this)
    }

    override fun onResume() {
        super.onResume()
        val params = dialog.window!!.attributes
        params.width = ViewGroup.LayoutParams.MATCH_PARENT
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT
        dialog.window!!.attributes = params as android.view.WindowManager.LayoutParams
    }


    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ok_button -> submitLabelForAlarm()
            R.id.cancel_button -> cancelDialog()
        }
    }

    private fun submitLabelForAlarm() {

    }

    private fun cancelDialog() {

    }
}