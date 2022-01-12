package com.quirkyalarm.screens.alarmsettings.dialog

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.quirkyalarm.R
import com.quirkyalarm.screens.alarmsettings.viewmodel.AlarmSettingViewModel
import com.quirkyalarm.screens.home.activity.HomeActivity
import kotlinx.android.synthetic.main.dialog_delete_alarm.*
import kotlinx.coroutines.ExperimentalCoroutinesApi

class AlarmDeleteDialog : DialogFragment(), View.OnClickListener {

    private val alarmSettingViewModel: AlarmSettingViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_delete_alarm, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    private fun initListener() {
        delete_button.setOnClickListener(this)
        cancel_button.setOnClickListener(this)
    }

    @ExperimentalCoroutinesApi
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.cancel_button -> {
                dismiss()
            }

            R.id.delete_button -> {
                alarmSettingViewModel.deleteAlarm()
                val intent = Intent(activity, HomeActivity::class.java)
                startActivity(intent)
                activity?.finish()
            }
        }
    }

    fun newInstance(): AlarmDeleteDialog {
        return AlarmDeleteDialog()
    }

    override fun onResume() {
        super.onResume()
        val params = dialog?.window?.attributes
        params?.width = ViewGroup.LayoutParams.MATCH_PARENT
        params?.height = ViewGroup.LayoutParams.WRAP_CONTENT
        dialog?.window?.attributes = params as android.view.WindowManager.LayoutParams
    }
}