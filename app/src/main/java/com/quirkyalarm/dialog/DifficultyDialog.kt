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
import com.quirkyalarm.dialog.adapter.DifficultyAdapter
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.DifficultyModel
import kotlinx.android.synthetic.main.dialog_difficulty.*

class DifficultyDialog: BaseDialogHelper(), ItemClickListener{

    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var mDifficultyList: ArrayList<DifficultyModel>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialog_difficulty, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog_recycler_view.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        initData(view)
    }

    fun newInstance(context: Context, viewModel: AlarmSettingViewModel): RepeatDialog {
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
        alarmSettingViewModel.difficultyList().observe(this, Observer<ArrayList<DifficultyModel>> { mAlarmList ->
            dialog_recycler_view.adapter = DifficultyAdapter(mAlarmList!!, this)
        })
    }

    override fun onItemClick(position: Int) {

    }
}