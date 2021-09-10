package com.quirkyalarm.screens.alarmsettings.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.activityViewModels
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.alarmsettings.alarmutils.AlarmViewUtils
import com.quirkyalarm.screens.alarmsettings.listener.AlarmSettingListener
import com.quirkyalarm.screens.alarmsettings.viewmodel.AlarmSettingViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.activity_alarm_setting.*
import net.cachapa.expandablelayout.ExpandableLayout


@AndroidEntryPoint
class AlarmSettingFragment : BaseFragment(R.layout.fragment_alarm_setting), View.OnClickListener {

    private val alarmSettingViewModel: AlarmSettingViewModel by activityViewModels()
    private lateinit var expandableRepeatLayout: ExpandableLayout
    private lateinit var expandableSnoozeLayout: ExpandableLayout
    private lateinit var expandableVolumeLayout: ExpandableLayout
    private lateinit var listener: AlarmSettingListener

    // Initializing the data locally here
    private lateinit var themeModel: ThemeModel
    private lateinit var difficultyModel: DifficultyModel
    private var alarmNotes: String = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        expandableRepeatLayout = view.findViewById(R.id.expandable_repeat_layout)
        expandableSnoozeLayout = view.findViewById(R.id.expandable_snooze_layout)
        expandableVolumeLayout = view.findViewById(R.id.expandable_volume_layout)
        initListener()
    }

    override fun onResume() {
        super.onResume()
        initTheme()
        initDifficultyLevel()
        initAlarmNote()
        initAlarmTime()
        initOnTimePickerDialogDismiss()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        listener = if (context is AlarmSettingListener) {
            context
        } else {
            throw ClassCastException("must implement AlarmSettingListener")
        }
    }

    private fun initListener() {
        expandableRepeatLayout.setOnClickListener(this)
        alarm_time_layout.setOnClickListener(this)
        animation_layout.setOnClickListener(this)
        difficulty_layout.setOnClickListener(this)
        repeat_layout.setOnClickListener(this)
        label_layout.setOnClickListener(this)
        snooze_layout.setOnClickListener(this)
        volume_layout.setOnClickListener(this)
        save_alarm.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.alarm_time_layout -> {
                listener.onRequestAlarmTime()
            }
            R.id.animation_layout -> {
                listener.onRequestAlarmTheme()
            }
            R.id.difficulty_layout -> {
                listener.onRequestDifficultyLevel(themeModel, difficultyModel)
            }

            R.id.label_layout -> {
                listener.onRequestAlarmNotes(alarmNote = alarmNotes)
            }

            R.id.save_alarm -> {
                listener.onSaveButtonClick()
            }
        }
    }

    private fun initTheme() {
        alarmSettingViewModel.getThemeDataById().observe(this, { themeData ->
            run {
                themeModel = themeData
                animation_name.text = themeModel.themeName
                context?.let {
                    AlarmViewUtils.setActivatedThemeImage(themeModel.themeId, it, animation_image)
                }
            }
        })
    }

    private fun initDifficultyLevel() {
        alarmSettingViewModel.getDifficultyForUpdate().observe(this, { diffData ->
            run {
                difficultyModel = diffData
                difficulty_name.text = difficultyModel.label
            }
        })
    }

    private fun initAlarmNote() {
        alarmSettingViewModel.mutableNote.observe(this, { note ->
            alarmNotes = note
            if (note.isEmpty()) label_name.text = getText(R.string.no_label)
            else label_name.text = note
        })
    }

    private fun initAlarmTime() {
        alarmSettingViewModel.alarmDateTime?.observe(this, { dateTime ->
            Log.d("TAG", "alarmABCTimeDataChangeHour" + dateTime.hour)
            val alarmTime = dateTime.hour.toString().plus(":").plus(dateTime.minute)
            alarm_time.text = alarmTime
        })
    }

    private fun initOnTimePickerDialogDismiss() {
        alarmSettingViewModel.onTimePickerDialogDismiss.observe(this, { onDismiss ->
            run {
                Log.d("TAG", "alarmABConDismiss")
                if (onDismiss) initAlarmTime()
            }
        })
    }
}