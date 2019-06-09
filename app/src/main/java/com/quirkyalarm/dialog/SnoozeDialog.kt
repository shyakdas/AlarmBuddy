package com.quirkyalarm.dialog

import android.arch.lifecycle.Observer
import android.content.Context
import android.os.Bundle
import android.support.v7.widget.LinearLayoutManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.base.BaseDialogHelper
import com.quirkyalarm.dialog.adapter.SnoozeAdapter
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.SnoozeModel
import kotlinx.android.synthetic.main.dialog_snooze.*

class SnoozeDialog : BaseDialogHelper(), ItemClickListener {
    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var mRepeatList: ArrayList<SnoozeModel>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialog_snooze, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        snooze_recycler_view.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        initData(view)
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
        alarmSettingViewModel.snoozeList().observe(this, Observer<ArrayList<SnoozeModel>> { mAlarmList ->
            snooze_recycler_view.adapter = SnoozeAdapter(mAlarmList!!, this)
        })
    }

    override fun onItemClick(position: Int) {

    }
}