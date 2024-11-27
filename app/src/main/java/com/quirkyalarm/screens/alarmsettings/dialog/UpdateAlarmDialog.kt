package com.quirkyalarm.screens.alarmsettings.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.quirkyalarm.R
import kotlinx.android.synthetic.main.dialog_update_alarm.*
import kotlinx.coroutines.ExperimentalCoroutinesApi

class UpdateAlarmDialog(val listener: DialogListener, val isBackPressed: Boolean = false) :
    DialogFragment(),
    View.OnClickListener {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_update_alarm, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    private fun initListener() {
        save_button.setOnClickListener(this)
        discard_button.setOnClickListener(this)
    }

    @ExperimentalCoroutinesApi
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.discard_button -> {
                if (isBackPressed) {
                    listener.onDiscardClick()
                } else {
                    dismiss()
                }
            }

            R.id.save_button -> {
                listener.onUpdateDialogSaveButtonClicked()
                dismiss()
            }
        }
    }

    fun newInstance(listener: DialogListener, isBackPressed: Boolean = false): UpdateAlarmDialog {
        return UpdateAlarmDialog(listener)
    }

    override fun onResume() {
        super.onResume()
        val params = dialog?.window?.attributes
        params?.width = ViewGroup.LayoutParams.MATCH_PARENT
        params?.height = ViewGroup.LayoutParams.WRAP_CONTENT
        dialog?.window?.attributes = params as android.view.WindowManager.LayoutParams
    }
}