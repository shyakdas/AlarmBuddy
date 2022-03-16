package com.quirkyalarm.screens.alarmsettings.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TimePicker
import android.widget.TimePicker.OnTimeChangedListener
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.quirkyalarm.R
import com.quirkyalarm.screens.addlabel.AddLabelDialog
import com.quirkyalarm.screens.alarmsettings.viewmodel.AlarmSettingViewModel
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import kotlinx.android.synthetic.main.dialog_time_picker.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class QuirkyAlarmTimePickerDialog : DialogFragment(), OnTimeChangedListener, View.OnClickListener {

    private val alarmSettingViewModel: AlarmSettingViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_time_picker, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView(view)
        initListener()
    }

    private fun initView(view: View) {
        val timePicker = view.findViewById<TimePicker>(R.id.addAlarmTimePicker)
        timePicker.setIs24HourView(DateFormat.is24HourFormat(requireContext()))
        timePicker.hour = alarmSettingViewModel.getAlarmDateTime()!!.hour
        timePicker.minute = alarmSettingViewModel.getAlarmDateTime()!!.minute
        timePicker.setOnTimeChangedListener(this)
    }

    private fun initListener() {
        ok_button.setOnClickListener(this)
        cancel_view.setOnClickListener(this)
    }

    fun newInstance(): AddLabelDialog {
        return AddLabelDialog()
    }

    override fun onResume() {
        super.onResume()
        val params = dialog?.window?.attributes
        params?.width = ViewGroup.LayoutParams.MATCH_PARENT
        params?.height = ViewGroup.LayoutParams.WRAP_CONTENT
        dialog?.window?.attributes = params as android.view.WindowManager.LayoutParams
    }

    override fun onTimeChanged(view: TimePicker?, hourOfDay: Int, minute: Int) {
        alarmSettingViewModel.setAlarmDateTime(
            alarmSettingViewModel.getAlarmDateTime()!!.withHour(hourOfDay)
        )
        alarmSettingViewModel.setAlarmDateTime(
            alarmSettingViewModel.getAlarmDateTime()!!.withMinute(minute)
        )

        if (alarmSettingViewModel.getIsChosenDateToday()) {
            // Chosen date is today. We have to check if the alarm is possible today.
            // If not possible, the date is changed to tomorrow.
            alarmSettingViewModel.setAlarmDateTime(
                LocalDateTime.of(
                    LocalDate.now(),
                    alarmSettingViewModel.getAlarmDateTime()!!.toLocalTime()
                )
            )
            if (!alarmSettingViewModel.getAlarmDateTime()!!.toLocalTime()
                    .isAfter(LocalTime.now())
            ) {
                //Date today NOT possible.
                alarmSettingViewModel.setAlarmDateTime(
                    alarmSettingViewModel.getAlarmDateTime()!!.plusDays(1)
                )
                alarmSettingViewModel.setIsChosenDateToday(false)
                alarmSettingViewModel.setHasUserChosenDate(false)
            }

            // Set the minDate.
            alarmSettingViewModel.setMinDate(
                alarmSettingViewModel.getAlarmDateTime()!!.toLocalDate()
            )
        } else {
            // Chosen date is NOT today. If the user has not chosen a different date
            // deliberately, we check whether alarm today is possible. If possible, we
            // change the date to today, otherwise it will stay as it is.
            // If the user has chosen a date deliberately, we do nothing.
            if (!alarmSettingViewModel.getHasUserChosenDate()) {
                if (alarmSettingViewModel.getAlarmDateTime()!!.toLocalTime()
                        .isAfter(LocalTime.now())
                ) {
                    // Date today possible.
                    alarmSettingViewModel.setAlarmDateTime(
                        LocalDateTime.of(
                            LocalDate.now(),
                            alarmSettingViewModel.getAlarmDateTime()!!.toLocalTime()
                        )
                    )
                    alarmSettingViewModel.setIsChosenDateToday(true)
                }
            }

            // Set the minDate.
            if (!alarmSettingViewModel.getAlarmDateTime()!!.toLocalTime()
                    .isAfter(LocalTime.now())
            ) {
                alarmSettingViewModel.setMinDate(LocalDate.now().plusDays(1))
            } else {
                alarmSettingViewModel.setMinDate(LocalDate.now())
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        alarmSettingViewModel.setAlarmTimePickerDialogDismiss()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ok_button -> {
                dismiss()
            }
            R.id.cancel_view -> {
                dismiss()
            }
        }
    }
}