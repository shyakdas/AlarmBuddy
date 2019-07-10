package com.quirkyalarm.dialog

import android.arch.lifecycle.Observer
import android.os.Bundle
import android.support.v7.widget.LinearLayoutManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.base.BaseDialogHelper
import com.quirkyalarm.dialog.adapter.RepeatAdapter
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.Repeat
import kotlinx.android.synthetic.main.dialog_repeat.*


class RepeatDialog : BaseDialogHelper(), ItemClickListener {

    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var mRepeatList: java.util.ArrayList<Repeat>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialog_repeat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repeat_recycler_view.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        initData(view)
    }

    fun newInstance(viewModel: AlarmSettingViewModel): RepeatDialog {
        val frag = RepeatDialog()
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
        alarmSettingViewModel.repeatList().observe(this, Observer<ArrayList<Repeat>> { mAlarmList ->
            mRepeatList = mAlarmList!!
            repeat_recycler_view.adapter = RepeatAdapter(mAlarmList, this)
        })
    }

    override fun onItemClick(position: Int) {
        if (position >= 0 && position <= mRepeatList.size) {
            if (mRepeatList[position].isSelected)
                mRepeatList[position].isSelected = false
            else
                mRepeatList[position].isSelected = true
        }
    }
}