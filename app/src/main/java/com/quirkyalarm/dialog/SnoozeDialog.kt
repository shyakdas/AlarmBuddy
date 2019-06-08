package com.quirkyalarm.dialog

import android.arch.lifecycle.Observer
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.base.BaseDialogHelper
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.RepeatModel
import kotlinx.android.synthetic.main.dialog_repeat.view.*

class SnoozeDialog : BaseDialogHelper(), ItemClickListener {
    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var mRepeatList: ArrayList<RepeatModel>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialog_snooze, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //todo all those stuffs
    }

    fun newInstance(context: Context, viewModel: AlarmSettingViewModel): SnoozeDialog {
        val frag = SnoozeDialog()
        alarmSettingViewModel = viewModel
        return frag
    }

    override fun onResume() {
        super.onResume()
        val params = dialog.window!!.attributes
        params.width = ViewGroup.LayoutParams.MATCH_PARENT
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT
        dialog.window!!.attributes = params as android.view.WindowManager.LayoutParams
    }

    private fun initData(view: View) {
        alarmSettingViewModel.repeatList().observe(this, Observer<ArrayList<RepeatModel>> { mAlarmList ->
            if (mAlarmList?.isEmpty()!!)
                view.repeat_recycler_view.adapter = RepeatAdapter(mAlarmList, this)
        })
    }

    override fun onItemClick(position: Int) {

    }
}