package com.quirkyalarm.screens.addlabel

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.quirkyalarm.R
import com.quirkyalarm.screens.alarmsettings.viewmodel.AlarmSettingViewModel
import kotlinx.android.synthetic.main.dialog_add_label.*


open class AddLabelDialog : DialogFragment(), View.OnClickListener {
    open lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private var alarmText = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_add_label, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initLabel()
    }

    open fun newInstance(
        viewModel: AlarmSettingViewModel,
        updateAlarmText: String
    ): AddLabelDialog {
        val frag = AddLabelDialog()
        alarmSettingViewModel = viewModel
        alarmText = updateAlarmText
        return frag
    }

    open fun initLabel() {
        label_edit_text.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.toString().length > 30) {
                    Toast.makeText(context, getString(R.string.label_message), Toast.LENGTH_SHORT)
                        .show()
                } else {
                    word_count.text = s?.length.toString().plus(getString(R.string.text_length))
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

        })
    }

    open fun initView() {
        ok_button.setOnClickListener(this)
        cancel_button.setOnClickListener(this)
        word_count.text = getString(R.string.default_text_length)
        label_edit_text.setText(alarmText)
    }

    override fun onResume() {
        super.onResume()
        val params = dialog?.window?.attributes
        params?.width = ViewGroup.LayoutParams.MATCH_PARENT
        params?.height = ViewGroup.LayoutParams.WRAP_CONTENT
        dialog?.window?.attributes = params as android.view.WindowManager.LayoutParams
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ok_button -> saveLabelForAlarm()
            R.id.cancel_button -> cancelDialog()
        }
    }

    private fun saveLabelForAlarm() {
        alarmSettingViewModel.onAlarmLabelEventLog(label_edit_text.text.toString().trim())
        alarmSettingViewModel.addNoteInAlarm(label_edit_text.text.toString().trim())
        dismiss()
    }

    private fun cancelDialog() {
        alarmSettingViewModel.onAlarmLabelDismissEventLog()
        dismiss()
    }
}