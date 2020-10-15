package com.quirkyalarm.viewmodel.home

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.multidex.BuildConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.Gson
import com.quirkyalarm.QuirkyAlarmApplication
import com.quirkyalarm.R
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.*
import com.quirkyalarm.services.AlarmTriggerService
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_ON
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.DIFFICULTY_LABEL_HIGH
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.DIFFICULTY_LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.DIFFICULTY_LABEL_MEDIUM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.EASY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAPPY_PENGU_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HARD
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.KITTY_PARTY_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.MEDIUM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGU_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.WORKOUT_HAM_THEME
import com.quirkyalarm.utils.QuirkyAlarmEvent
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ADD_ALARM_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_DIFFICULTY_LEVEL_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_TAP_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_THEME_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_TIME_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_TOGGLE_STATUS_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CLICK
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.PRIVACY_POLICY_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.RATE_US_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.TYPE
import com.quirkyalarm.viewmodel.base.BaseViewModel
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap
import kotlin.math.abs


class HomeViewModel(application: Application) : BaseViewModel(application) {
    private var mutableAlarmItem = MutableLiveData<List<AlarmModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase? =
        QuirkyAlarmDatabase.getAppDatabase(getApplication())
    private var quirkyThemeDao: QuirkyDao? = quirkyAlarmDatabase?.quirkyDao()
    private var mutableThemeList = MutableLiveData<List<ThemeModel>>()
    private var compositeDisposable = CompositeDisposable()
    private val mutableDifficultyLevelList = MutableLiveData<List<DifficultyModel>>()
    private val converterL: ConverterUtils = ConverterUtils()
    private var mFireBaseRemoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
    private var fireBaseDefaultMap: HashMap<String, Any>? = null
    var fireBaseRemoteData = MutableLiveData<Int>()
    private var converterUtils = ConverterUtils()

    fun initThemeData(): LiveData<List<ThemeModel>> {
        quirkyAlarmDatabase?.quirkyDao()?.getThemeList()?.subscribeOn(
            Schedulers.io()
        )?.observeOn(AndroidSchedulers.mainThread())?.subscribe { itemList ->
            if (itemList.isEmpty()) {
                insertThemeIntoDb()
            } else {
                mutableThemeList.value = itemList as ArrayList<ThemeModel>
            }
        }?.let { compositeDisposable.add(it) }
        return mutableThemeList
    }

    fun initAlarmData(): LiveData<List<AlarmModel>> {
        quirkyAlarmDatabase?.quirkyDao()?.getAlarmList()?.subscribeOn(Schedulers.io())?.observeOn(
            AndroidSchedulers.mainThread()
        )?.subscribe { alarmList ->
            mutableAlarmItem.value = alarmList
        }?.let { compositeDisposable.add(it) }

        return mutableAlarmItem
    }

    /**
     * This is a method by which we can find the activated alarm
     */
    fun initActivatedAlarm() {
        quirkyAlarmDatabase?.quirkyDao()?.getActivatedAlarm(true)?.subscribeOn(Schedulers.io())
            ?.observeOn(
                AndroidSchedulers.mainThread()
            )?.subscribe { alarmList ->
                alarmList?.let {

                }
                val now = System.currentTimeMillis()

                val tempArrayList = ArrayList<AlarmModel>()
                alarmList.forEach {
                    if (it.alarm_time_millis > now) {
                        tempArrayList.add(it)
                        Log.e("TAG", "AddingAlarm $it")
                    }
                }

                if (tempArrayList.isEmpty()) {
                    tempArrayList.addAll(alarmList)
                }

                if (tempArrayList.isNotEmpty()) {
                    val closest: AlarmModel =
                        Collections.min(tempArrayList) { d1, d2 ->
                            val diff1: Long = abs(d1.alarm_time_millis)
                            val diff2: Long = abs(d2.alarm_time_millis)
                            diff1.compareTo(diff2)
                        }

                    // Remaining time Calculation
                    val systemCalendar = Calendar.getInstance()
                    systemCalendar.timeInMillis = System.currentTimeMillis()

                    val alarmCalendar = Calendar.getInstance()
                    alarmCalendar.timeInMillis = closest.alarm_time_millis


                    val simpleDateFormat = SimpleDateFormat("HH:mm", Locale.US)
                    val startDate: Date =
                        simpleDateFormat.parse(simpleDateFormat.format(systemCalendar.timeInMillis))!!
                    val endDate =
                        simpleDateFormat.parse(simpleDateFormat.format(alarmCalendar.timeInMillis))!!

                    var difference = endDate.time - startDate.time
                    if (difference < 0) {
                        val dateMax = simpleDateFormat.parse("24:00:00")
                        val dateMin = simpleDateFormat.parse("00:00:00")
                        dateMax?.let { max ->
                            dateMin?.let { min ->
                                difference = max.time - startDate.time + (endDate.time - min.time)
                            }
                        }
                    }
                    val days = (difference / (1000 * 60 * 60 * 24)).toInt()
                    val hours =
                        ((difference - 1000 * 60 * 60 * 24 * days) / (1000 * 60 * 60)).toInt()
                    val min =
                        (difference - 1000 * 60 * 60 * 24 * days - 1000 * 60 * 60 * hours).toInt() / (1000 * 60)
                    val sec =
                        (difference - 1000 * 60 * 60 * 24 * days - 1000 * 60 * 60 * hours - 1000 * 60 * min).toInt() / 1000

                    Log.i("log_tag", "Hours: $hours, Mins: $min, Secs: $sec")
                    var remainingTime = 0

                    val alarmRepeatDaysArrayList =
                        converterUtils.jsonToRepeatItemList(closest.mAlarmRepeatDays)!!

                    val selectedWeekDays = ArrayList<RepeatModel>()
                    alarmRepeatDaysArrayList.forEach {
                        if (it.isSelected) {
                            selectedWeekDays.add(it)
                        }
                    }

                    if (selectedWeekDays.isNotEmpty()) {
                        var systemCurrentDay = systemCalendar.get(Calendar.DAY_OF_WEEK)
                        var numberOfDayRemaining = 0
                        for (i in 1..7) {
                            if (systemCurrentDay >= 9) {
                                systemCurrentDay = 2
                            }

                            if (!alarmRepeatDaysArrayList[systemCurrentDay - 2].isSelected) {
                                numberOfDayRemaining++
                                systemCurrentDay++
                            } else {
                                break
                            }
                        }
                        Log.e("TAG", "remainingData $numberOfDayRemaining")
                        remainingTime =
                            (hours * 3600000) + (min * 60000) + (numberOfDayRemaining * 86400000)
                    } else {
                        remainingTime = (hours * 3600000) + (min * 60000)
                    }

                    // Call the service and pass the remaining time
                    val serviceIntent = Intent(
                        QuirkyAlarmApplication.applicationContext(),
                        AlarmTriggerService::class.java
                    )
                    serviceIntent.putExtra(QuirkyAlarmConstant.TRIGGER_ALARM, true)
                    serviceIntent.putExtra(QuirkyAlarmConstant.ALARM_KEY, Gson().toJson(closest))
                    serviceIntent.putExtra(
                        QuirkyAlarmConstant.REMAINING_ALARM_TIME,
                        remainingTime.toString()
                    )
                    QuirkyAlarmApplication.applicationContext().startService(serviceIntent)

                } else {
                    // If the there is no other alarm stop the foreground service
                    if (isServiceRunningInForeground(
                            QuirkyAlarmApplication.applicationContext(),
                            AlarmTriggerService::class.java
                        )
                    ) {
                        val serviceIntent = Intent(
                            QuirkyAlarmApplication.applicationContext(),
                            AlarmTriggerService::class.java
                        )
                        serviceIntent.putExtra(QuirkyAlarmConstant.DELETE_NOTIFICATION, true)
                        QuirkyAlarmApplication.applicationContext().startService(serviceIntent)
                    }
                }
            }?.let { compositeDisposable.add(it) }
    }

    private fun isServiceRunningInForeground(
        context: Context,
        serviceClass: Class<*>
    ): Boolean {
        val manager =
            context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                if (service.foreground) {
                    return true
                }
            }
        }
        return false
    }

    fun initDifficultyData(): LiveData<List<DifficultyModel>> {
        quirkyAlarmDatabase?.quirkyDao()?.getDifficultyList()?.subscribeOn(Schedulers.io())
            ?.observeOn(AndroidSchedulers.mainThread())
            ?.subscribe { itemList ->
                if (itemList.isEmpty()) {
                    insertDifficultyLevelIntoDb()
                } else {
                    mutableDifficultyLevelList.value = itemList as ArrayList<DifficultyModel>?
                }
            }?.let { compositeDisposable.add(it) }
        return mutableDifficultyLevelList
    }

    private fun insertDifficultyLevelIntoDb() {
        Single.fromCallable {
            quirkyThemeDao?.insertDifficultyLevel(
                getDifficultyData()
            )
        }
            .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe()
    }

    fun updateAlarmStatus(alarmId: Long, alarmStatus: Boolean) {
        compositeDisposable.addAll(
            Single.fromCallable {
                quirkyThemeDao?.updateAlarmStatus(alarmStatus, alarmId)
            }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                .subscribe()
        )
        initActivatedAlarm()
    }

    private fun getDifficultyData(): ArrayList<DifficultyModel> {
        val demoList: ArrayList<DifficultyModel> = ArrayList()
        demoList.add(
            DifficultyModel(
                difficultyId = DIFFICULTY_LABEL_LOW,
                label = EASY,
                isActive = true,
                mList = converterL.themeItemListToJson(getAllCatItems())
            )
        )
        demoList.add(
            DifficultyModel(
                difficultyId = DIFFICULTY_LABEL_MEDIUM,
                label = MEDIUM,
                isActive = false,
                mList = converterL.themeItemListToJson(getAllHamsterItem())
            )
        )
        demoList.add(
            DifficultyModel(
                difficultyId = DIFFICULTY_LABEL_HIGH,
                label = HARD,
                isActive = false,
                mList = converterL.themeItemListToJson(getAllPengueItem())
            )
        )

        return demoList
    }

    private fun insertThemeIntoDb() {
        Single.fromCallable {
            quirkyThemeDao?.insertTheme(
                getThemeListData()
            )
        }
            .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe()
    }

    private fun getThemeListData(): ArrayList<ThemeModel> {
        val demoList: ArrayList<ThemeModel> = ArrayList()
        demoList.add(
            ThemeModel(
                themeId = CAT_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_kitty_party,
                themeName = KITTY_PARTY_THEME,
                isActiveTheme = true,
                mList = converterL.themeItemListToJson(getCatItem())
            )
        )

        demoList.add(
            ThemeModel(
                themeId = HAMSTER_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_hamster,
                themeName = WORKOUT_HAM_THEME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getHamsterItem())
            )
        )

        demoList.add(
            ThemeModel(
                themeId = PENGU_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_pengu,
                themeName = HAPPY_PENGU_THEME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getPengueItem())
            )
        )
        return demoList
    }

    private fun getCatItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        return demoList
    }

    private fun getAllCatItems(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        return demoList
    }

    private fun getAllHamsterItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        return demoList
    }

    private fun getAllPengueItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        return demoList
    }

    private fun getHamsterItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        return demoList
    }

    private fun getPengueItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        return demoList
    }

    fun initFireBaseRemoteConfig() {
        fireBaseDefaultMap = HashMap()
        fireBaseDefaultMap!![QuirkyAlarmConstant.VERSION_CODE_KEY] =
            mFireBaseRemoteConfig.setDefaults(fireBaseDefaultMap!!)
        mFireBaseRemoteConfig.setConfigSettings(
            FirebaseRemoteConfigSettings.Builder().setDeveloperModeEnabled(BuildConfig.DEBUG)
                .build()
        )
        mFireBaseRemoteConfig.fetch()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    mFireBaseRemoteConfig.activateFetched()
                    fireBaseRemoteData.value =
                        mFireBaseRemoteConfig.getDouble(QuirkyAlarmConstant.VERSION_CODE_KEY)
                            .toInt()
                }
            }
    }

    fun addAlarmClickLogEvent() {
        Analytics.event(ADD_ALARM_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun privacyClickLogEvent() {
        Analytics.event(PRIVACY_POLICY_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun rateUsClickLogEvent() {
        Analytics.event(RATE_US_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun alarmClickLogEvent(alarmModel: AlarmModel) {

        val alarmDifficultyLevel: String = when (alarmModel.difficultyId) {
            DIFFICULTY_LABEL_LOW -> EASY
            DIFFICULTY_LABEL_MEDIUM -> MEDIUM
            DIFFICULTY_LABEL_HIGH -> HARD
            else -> EASY
        }

        val alarmTheme: String = when (alarmModel.themeId) {
            CAT_THEME_KEY -> KITTY_PARTY_THEME
            DIFFICULTY_LABEL_MEDIUM -> WORKOUT_HAM_THEME
            DIFFICULTY_LABEL_HIGH -> HAPPY_PENGU_THEME
            else -> KITTY_PARTY_THEME
        }

        Analytics.event(ALARM_TAP_EVENT).prop(ALARM_TIME_EVENT, alarmModel.mAlarmTime)
            .prop(ALARM_DIFFICULTY_LEVEL_EVENT, alarmDifficultyLevel)
            .prop(ALARM_THEME_EVENT, alarmTheme)
            .logEvent()

    }

    fun alarmToogleOffORONEventLog(alarmToogleStatus: Boolean, alarmModel: AlarmModel) {
        var alarmStatus = if (alarmToogleStatus) {
            ALARM_ON
        } else {
            QuirkyAlarmConstant.ALARM_OFF
        }
        val alarmDifficultyLevel: String = when (alarmModel.difficultyId) {
            DIFFICULTY_LABEL_LOW -> EASY
            DIFFICULTY_LABEL_MEDIUM -> MEDIUM
            DIFFICULTY_LABEL_HIGH -> HARD
            else -> EASY
        }

        val alarmTheme: String = when (alarmModel.themeId) {
            CAT_THEME_KEY -> KITTY_PARTY_THEME
            DIFFICULTY_LABEL_MEDIUM -> WORKOUT_HAM_THEME
            DIFFICULTY_LABEL_HIGH -> HAPPY_PENGU_THEME
            else -> KITTY_PARTY_THEME
        }
        val selectedRepeatDays = ArrayList<String>()
        val repeatDays: ArrayList<RepeatModel> =
            converterUtils.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>

        repeatDays.forEach {
            if (it.isSelected) selectedRepeatDays.add(it.days)
        }
        val days = android.text.TextUtils.join(" , ", selectedRepeatDays)
        Analytics.event(ALARM_TOGGLE_STATUS_EVENT)
            .prop(ALARM_TOGGLE_STATUS_EVENT, alarmStatus)
            .prop(ALARM_TIME_EVENT, alarmModel.mAlarmTime)
            .prop(ALARM_DIFFICULTY_LEVEL_EVENT, alarmDifficultyLevel)
            .prop(ALARM_THEME_EVENT, alarmTheme)
            .prop(QuirkyAlarmEvent.ALARM_LABEL_EVENT, alarmModel.mAlarmLabel)
            .prop(QuirkyAlarmEvent.ALARM_REPEAT_EVENT, days)
            .prop(QuirkyAlarmEvent.ALARM_SNOOZE_EVENT, alarmModel.snoozeTime.toString()).logEvent()
    }
}