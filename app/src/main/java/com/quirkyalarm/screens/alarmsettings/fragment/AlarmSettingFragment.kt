package com.quirkyalarm.screens.alarmsettings.fragment

import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import android.text.format.DateFormat
import android.util.Log
import android.view.View
import android.widget.SeekBar
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.listener.OnSnoozeListener
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.SnoozeModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.alarmsettings.alarmutils.AlarmViewUtils
import com.quirkyalarm.screens.alarmsettings.listener.AlarmSettingListener
import com.quirkyalarm.screens.alarmsettings.viewmodel.AlarmSettingViewModel
import com.quirkyalarm.screens.repeat.RepeatAdapter
import com.quirkyalarm.screens.snooze.SnoozeAdapter
import com.quirkyalarm.utils.QuirkyAlarmExoPlayer
import com.quirkyalarm.utils.QuirkyAlarmUtils
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_alarm_setting.*
import kotlinx.android.synthetic.main.include_repeat.*
import kotlinx.android.synthetic.main.include_snooze.*
import kotlinx.android.synthetic.main.include_volume.*
import net.cachapa.expandablelayout.ExpandableLayout
import java.text.DateFormatSymbols
import java.time.format.DateTimeFormatter


@AndroidEntryPoint
class AlarmSettingFragment : BaseFragment(R.layout.fragment_alarm_setting), View.OnClickListener,
    OnSnoozeListener, ItemClickListener {

    private val alarmSettingViewModel: AlarmSettingViewModel by activityViewModels()
    private lateinit var expandableRepeatLayout: ExpandableLayout
    private lateinit var expandableSnoozeLayout: ExpandableLayout
    private lateinit var expandableVolumeLayout: ExpandableLayout
    private lateinit var listener: AlarmSettingListener

    // Initializing the data locally here
    private lateinit var themeModel: ThemeModel
    private lateinit var difficultyModel: DifficultyModel
    private var alarmNotes: String = ""
    private lateinit var mRepeatList: ArrayList<RepeatModel>
    private lateinit var mSnoozeList: ArrayList<SnoozeModel>
    private lateinit var snoozeModel: SnoozeModel
    private var isExpandable: Boolean = false
    private lateinit var audioManager: AudioManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        expandableRepeatLayout = view.findViewById(R.id.expandable_repeat_layout)
        expandableSnoozeLayout = view.findViewById(R.id.expandable_snooze_layout)
        expandableVolumeLayout = view.findViewById(R.id.expandable_volume_layout)
        initListener()
        audioManager = requireActivity().getSystemService(Context.AUDIO_SERVICE) as AudioManager
        volumeSeekBar.max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        volumeSeekBar.progress = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        initLayoutManager()
        setVolumeLevelText()
    }

    override fun onResume() {
        super.onResume()
        initTheme()
        initDifficultyLevel()
        initAlarmNote()
        initAlarmTime()
        initOnTimePickerDialogDismiss()
        initRepeatList()
        initSnoozeList()
        initVolume()
        initSnoozeTime()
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
        if (!isExpandable) {
            when (v?.id) {
                R.id.alarm_time_layout -> {
                    trackClickEvent(QuirkyAnalyticsEventsKey.ALARM_CLOCK)
                    listener.onRequestAlarmTime()
                }
                R.id.animation_layout -> {
                    trackClickEvent(QuirkyAnalyticsEventsKey.ALARM_BUDDY)
                    listener.onRequestAlarmTheme()
                }
                R.id.difficulty_layout -> {
                    trackClickEvent(QuirkyAnalyticsEventsKey.ALARM_DIFFICULTY)
                    listener.onRequestDifficultyLevel(themeModel, difficultyModel)
                }

                R.id.label_layout -> {
                    trackClickEvent(QuirkyAnalyticsEventsKey.ALARM_LABEL)
                    listener.onRequestAlarmNotes(alarmNote = alarmNotes)
                }

                R.id.save_alarm -> {
                    trackClickEvent(QuirkyAnalyticsEventsKey.SAVE_ALARM)
                    listener.onSaveButtonClick()
                }

                R.id.repeat_layout -> {
                    trackClickEvent(QuirkyAnalyticsEventsKey.ALARM_REPEAT)
                    navigateToAlarmRepeat()
                }

                R.id.snooze_layout -> {
                    trackClickEvent(QuirkyAnalyticsEventsKey.ALARM_SNOOZE)
                    navigateToSnooze()
                }

                R.id.volume_layout -> {
                    trackClickEvent(QuirkyAnalyticsEventsKey.ALARM_VOLUME)
                    navigateToVolumeLayout()
                }

                R.id.expandable_repeat_layout -> {
                    navigateToAlarmRepeat()
                }
                R.id.expandable_snooze_layout -> {
                    navigateToSnooze()
                }

                R.id.expandable_volume_layout -> {
                    navigateToVolumeLayout()
                }
            }
        } else {
            if (v?.id == R.id.vibrationImage) {
                trackClickEvent(QuirkyAnalyticsEventsKey.VIBRATION_TOGGLE_ON_OFF)
                setVibration()
            } else {
                collapseExpandableView()
            }
        }
    }

    private fun initLayoutManager() {
        repeat_recycler_view.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        snooze_recycler_view.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
    }

    private fun navigateToAlarmRepeat() {
        if (expandableRepeatLayout.isExpanded) {
            view_five.visibility = View.VISIBLE
            expandableRepeatLayout.collapse()
            viewVisibilityGone(expandableRepeatLayout)
            isExpandable = false
            viewVisibilityIsVisible(save_alarm)
            viewVisibilityGone(bottom_view)
        } else {
            viewVisibilityIsVisible(bottom_view)
            isExpandable = true
            viewVisibilityGone(save_alarm)
            view_five.visibility = View.GONE
            viewVisibilityIsVisible(expandableRepeatLayout)
            expandableRepeatLayout.expand()
            setRepeatAdapter()
        }
        setButtonVisibility()
    }

    private fun navigateToSnooze() {
        if (expandableSnoozeLayout.isExpanded) {
            view_seven.visibility = View.VISIBLE
            expandableSnoozeLayout.collapse()
            isExpandable = false
            viewVisibilityIsVisible(save_alarm)
            viewVisibilityIsVisible(bottom_view)
        } else {
            viewVisibilityGone(save_alarm)
            viewVisibilityGone(bottom_view)
            isExpandable = true
            viewVisibilityIsVisible(expandableSnoozeLayout)
            view_seven.visibility = View.GONE
            expandableSnoozeLayout.expand()
        }
        setButtonVisibility()
    }

    private fun setVibration() {
        if (expandableVolumeLayout.isExpanded) {
            if (alarmSettingViewModel.getAlarmVibrationStatus()) {
                trackClickEventWithData(QuirkyAnalyticsEventsKey.VIBRATION_TOGGLE_ON_OFF, "OFF")
                // Off the Vibration
                alarmSettingViewModel.setAlarmVibration(false)
                vibrationImage.setImageResource(R.drawable.ic_vibration_black)
                vibrationImage.setBackgroundResource(R.drawable.background_circle_white)
            } else {
                //  Vibration ON
                trackClickEventWithData(QuirkyAnalyticsEventsKey.VIBRATION_TOGGLE_ON_OFF, "ON")
                alarmSettingViewModel.setAlarmVibration(true)
                vibrationImage.setImageResource(R.drawable.ic_vibration_white)
                vibrationImage.setBackgroundResource(R.drawable.background_circle_blue)
            }
            alarmSettingViewModel.setAlarmVibration(alarmSettingViewModel.getAlarmVibrationStatus())
        }
    }

    private fun navigateToVolumeLayout() {
        if (expandableVolumeLayout.isExpanded) {
            expandableVolumeLayout.collapse()
            isExpandable = false
            viewVisibilityIsVisible(save_alarm)
            viewVisibilityIsVisible(bottom_view)
            view_four.visibility = View.VISIBLE
        } else {
            vibrationImage.setOnClickListener(this)
            viewVisibilityGone(save_alarm)
            viewVisibilityGone(bottom_view)
            isExpandable = true
            viewVisibilityIsVisible(expandableVolumeLayout)
            view_four.visibility = View.GONE
            expandableVolumeLayout.expand()
            adjustAlarmVolume()
        }
        initVolume()
        setButtonVisibility()
    }

    private fun setVolumeLevelText() {
        volumeLevelText.text =
            QuirkyAlarmUtils.getSystemCurrentVolume(requireContext()).toString().plus(" % ")
        initVolume()
    }

    private fun collapseExpandableView() {
        when {
            expandableRepeatLayout.isExpanded -> {
                navigateToAlarmRepeat()
            }
            expandableSnoozeLayout.isExpanded -> {
                navigateToSnooze()
            }
            expandableVolumeLayout.isExpanded -> {
                navigateToVolumeLayout()
            }
        }
        isExpandable = false
        setButtonVisibility()
        QuirkyAlarmExoPlayer.releasePlayer()
    }

    private fun initTheme() {
        alarmSettingViewModel.getThemeDataById().observe(this) { themeData ->
            run {
                themeModel = themeData
                animation_name.text = themeModel.themeName
                context?.let {
                    AlarmViewUtils.setActivatedThemeImage(themeModel.themeId, it, animation_image)
                }
            }
        }
    }

    private fun initDifficultyLevel() {
        alarmSettingViewModel.getDifficultyForUpdate().observe(this) { diffData ->
            run {
                difficultyModel = diffData
                difficulty_name.text = difficultyModel.label
            }
        }
    }

    private fun initAlarmNote() {
        alarmSettingViewModel.mutableNote.observe(this) { note ->
            alarmNotes = note
            if (note.isEmpty()) label_name.text = getText(R.string.no_label)
            else label_name.text = note
        }
    }

    private fun initAlarmTime() {
        alarmSettingViewModel.alarmDateTime?.observe(this) { dateTime ->
            val inFormatter = DateTimeFormatter.ofPattern("hh:mm a")
            val outFormatter = DateTimeFormatter.ofPattern("HH:mm")

            if (DateFormat.is24HourFormat(requireContext())) {
                alarm_time.text = outFormatter.format(dateTime)
            } else {
                alarm_time.text = inFormatter.format(dateTime)
            }
        }
    }

    private fun initOnTimePickerDialogDismiss() {
        alarmSettingViewModel.onTimePickerDialogDismiss.observe(this) { onDismiss ->
            run {
                Log.d("TAG", "alarmABConDismiss")
                if (onDismiss) initAlarmTime()
            }
        }
    }

    private fun initRepeatList() {
        alarmSettingViewModel.getRepeatList().observe(this) { mRepeatData ->
            mRepeatList = mRepeatData
            displayRepeatOptions()
        }
    }

    private fun initSnoozeList() {
        alarmSettingViewModel.getSnoozeList().observe(this) { mSnoozeData ->
            mSnoozeList = mSnoozeData
            snoozeModel = mSnoozeList[0]
            snooze_recycler_view.adapter = SnoozeAdapter(mSnoozeList, this)
        }
    }

    private fun initVolume() {
        volumeRateView.text =
            QuirkyAlarmUtils.getSystemCurrentVolume(requireContext()).toString().plus(" % ")
    }

    override fun onSnoozeClick(position: Int) {
        if (position > 0 && position <= mSnoozeList.size) {
            if (snoozeModel != mSnoozeList[position])
                snoozeModel = mSnoozeList[position]
        }
        // Setting the snooze data
        alarmSettingViewModel.setSnoozeIntervalInMins(snoozeIntervalInMins = snoozeModel.snoozeTime)
        initSnoozeTime()
    }

    private fun initSnoozeTime() {
        snooze_name.text = alarmSettingViewModel.getSnoozeIntervalInMins().toString().plus(" min")
        val indexOf =
            mSnoozeList.indexOf(SnoozeModel(alarmSettingViewModel.getSnoozeIntervalInMins(), false))
        if (indexOf > 0) {
            mSnoozeList.forEach {
                it.isSelected = false
            }
            mSnoozeList[indexOf].isSelected = true
        }
    }

    override fun onItemClick(position: Int) {
        if (position >= 0 && position <= mRepeatList.size) {
            mRepeatList[position].isSelected = !mRepeatList[position].isSelected
            if (mRepeatList[position].isSelected) {
                if (alarmSettingViewModel.getRepeatDays() == null) {
                    alarmSettingViewModel.setRepeatDays(ArrayList())
                }
                alarmSettingViewModel.getRepeatDays()?.add(position + 1)
            } else {
                alarmSettingViewModel.getRepeatDays()?.remove(position + 1)
            }
            // track event
            trackClickEventWithData(
                QuirkyAnalyticsEventsKey.ON_REPEAT_DAY_SELECTED,
                mRepeatList[position].toString()
            )
        }
        initSetAlarmRepeatDaysText()
    }

    private fun initSetAlarmRepeatDaysText() {
        val selectedRepeatList = ArrayList<String>()
        mRepeatList.forEach {
            if (it.isSelected) {
                selectedRepeatList.add(it.days.substring(0, 2))
            }
        }
        if (selectedRepeatList.isNotEmpty()) {
            // In case the selected repeat list is not empty we are setting the repeat on
            alarmSettingViewModel.setIsRepeatOn(true)
        } else {
            alarmSettingViewModel.setIsRepeatOn(false)
        }
        if (selectedRepeatList.size == 7) {
            repeat_name.text = getString(R.string.every_day)
        } else {
            repeat_name.text = android.text.TextUtils.join(" , ", selectedRepeatList)
        }
        selectedRepeatList.clear()
    }

    private fun setAudioManagerVolume(progress: Int) {
        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            progress,
            0
        )
    }

    private fun setRepeatAdapter() {
        repeat_recycler_view.adapter =
            RepeatAdapter(
                getWidthAndHeight(),
                mRepeatList,
                this
            )
    }

    private fun getWidthAndHeight(): Int {
        val widthAndHeight = repeat_recycler_view.width
        return widthAndHeight / 8
    }

    private fun setButtonVisibility() {
        if (isExpandable)
            viewVisibilityGone(save_alarm)
        else
            viewVisibilityIsVisible(save_alarm)
    }

    private fun adjustAlarmVolume() {
        volumeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStopTrackingTouch(seekBar: SeekBar) {
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
            }


            override fun onProgressChanged(
                seekBar: SeekBar,
                progress: Int,
                fromUser: Boolean
            ) {
                QuirkyAlarmExoPlayer.releasePlayer()
                QuirkyAlarmUtils.initMusicForVolume(
                    alarmSettingViewModel.activatedThemeDataId,
                    context!!
                )
                trackClickEventWithData(QuirkyAnalyticsEventsKey.VOLUME_SET, progress.toString())
                setAudioManagerVolume(progress)
                alarmSettingViewModel.setAlarmVolume(progress)
                setVolumeLevelText()
            }
        })
    }

    private fun displayRepeatOptions() {
        if (alarmSettingViewModel.getIsRepeatOn()) {
            alarmSettingViewModel.setIsRepeatOn(true)
            val str = StringBuilder()
            for (i in 0 until alarmSettingViewModel.getRepeatDays()!!.size) {
                val day =
                    if (alarmSettingViewModel.getRepeatDays()!![i] + 1 > 7) 1 else alarmSettingViewModel.getRepeatDays()!![i] + 1

                val indexOf =
                    mRepeatList.indexOf(
                        RepeatModel(
                            DateFormatSymbols().shortWeekdays[day].substring(0, 3), false
                        )
                    )
                if (indexOf > 0) {
                    mRepeatList[indexOf].isSelected = true
                }
                str.append(DateFormatSymbols().shortWeekdays[day].substring(0, 2))
                if (i < alarmSettingViewModel.getRepeatDays()!!.size - 1) {
                    str.append(", ")
                }
            }
            repeat_name.text = str.toString()
        } else {
            alarmSettingViewModel.setIsRepeatOn(false)
            repeat_name.text = ""
        }
    }
}