package com.quirkyalarm.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.base.BaseDialogHelper
import com.quirkyalarm.model.AlarmModel
import kotlinx.android.synthetic.main.dialog_delete.*

class DeleteDialog : BaseDialogHelper(), View.OnClickListener {
    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var alarmModel: AlarmModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_delete, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
    }

    private fun initView() {
        cancel_button.setOnClickListener(this)
        delete_button.setOnClickListener(this)
    }

    override fun onResume() {
        super.onResume()
        val params = dialog?.window!!.attributes
        params.width = ViewGroup.LayoutParams.MATCH_PARENT
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT
        dialog?.window!!.attributes = params as android.view.WindowManager.LayoutParams
    }

    fun newInstance(viewModel: AlarmSettingViewModel, model: AlarmModel): DeleteDialog {
        val frag = DeleteDialog()
        alarmModel = model
        alarmSettingViewModel = viewModel
        return frag
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.cancel_button -> {
                alarmSettingViewModel.confirmDelete(false, alarmModel)
                dismiss()
            }

            R.id.delete_button -> {
                alarmSettingViewModel.confirmDelete(true, alarmModel)
                dismiss()
            }
        }
    }
}