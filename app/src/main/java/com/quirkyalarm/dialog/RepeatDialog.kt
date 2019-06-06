package com.quirkyalarm.dialog

import android.annotation.SuppressLint
import android.app.Activity
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Context
import android.support.v7.app.AlertDialog
import android.support.v7.widget.LinearLayoutManager
import android.view.LayoutInflater
import android.view.View
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.base.BaseDialogHelper
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.RepeatModel
import kotlinx.android.synthetic.main.dialog_repeat.view.*

@SuppressLint("InflateParams")
class RepeatDialog(context: Context) : BaseDialogHelper(), ItemClickListener {

    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var mRepeatList: ArrayList<RepeatModel>

    //Dialog view
    override val dialogView: View by lazy {
        val view: View = LayoutInflater.from(context).inflate(R.layout.dialog_repeat, null)
        view.repeat_recycler_view.layoutManager = LinearLayoutManager(context)
        view
    }

    override fun create(): AlertDialog {
        initViewMode()
        return super.create()
    }

    private fun initViewMode() {
        alarmSettingViewModel = ViewModelProviders.of(this).get(AlarmSettingViewModel::class.java)
    }

    private fun initData(view: View) {
        alarmSettingViewModel.repeatList().observe(this, Observer<ArrayList<RepeatModel>> { mAlarmList ->
            if (mAlarmList?.isEmpty()!!)
                view.repeat_recycler_view.adapter = RepeatAdapter(this, mAlarmList, this)
        })
    }

    override val builder: AlertDialog.Builder = AlertDialog.Builder(context).setView(dialogView)

    //View click listener as extension function
    private fun View.setClickListenerToDialogIcon(func: (() -> Unit)?) =
        setOnClickListener {
            func?.invoke()
            dialog?.dismiss()
        }

    override fun onItemClick(position: Int) {

    }
}