package com.quirkyalarm.dialog

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.base.BaseDialogHelper
import com.quirkyalarm.model.RepeatModel

class SaveAlarmDialog : BaseDialogHelper() {

    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var mRepeatList: ArrayList<RepeatModel>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_save_alarm, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //todo all those stuffs
    }

    override fun onResume() {
        super.onResume()
        val params = dialog?.window!!.attributes
        params.width = ViewGroup.LayoutParams.MATCH_PARENT
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT
        dialog?.window!!.attributes = params as android.view.WindowManager.LayoutParams
    }

    fun newInstance(context: Context, viewModel: AlarmSettingViewModel): SaveAlarmDialog {
        val frag = SaveAlarmDialog()
        alarmSettingViewModel = viewModel
        return frag
    }
}