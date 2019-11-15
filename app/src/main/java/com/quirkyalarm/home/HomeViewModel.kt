package com.quirkyalarm.home

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_NAME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.DIFFICULTY_LABEL_HIGH
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.DIFFICULTY_LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.DIFFICULTY_LABEL_MEDIUM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME_NAME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGUE_THEME_NAME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGU_THEME_KEY
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers

class HomeViewModel(application: Application) : BaseViewModel(application) {
    private var mutableAlarmItem = MutableLiveData<List<AlarmModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase =
        QuirkyAlarmDatabase.getAppDatabase(getApplication())!!
    private var quirkyThemeDao: QuirkyDao = quirkyAlarmDatabase.quirkyDao()
    private var mutableThemeList = MutableLiveData<List<ThemeModel>>()
    private var compositeDisposable = CompositeDisposable()
    private val mutableDifficultyLevelList = MutableLiveData<List<DifficultyModel>>()
    private val converterL: ConverterUtils = ConverterUtils()


    fun initThemeData(): LiveData<List<ThemeModel>> {
        compositeDisposable.add(quirkyAlarmDatabase.quirkyDao().getThemeList().subscribeOn(
            Schedulers.io()
        )
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { itemList ->
                if (itemList.isEmpty()) {
                    insertThemeIntoDb()
                } else {
                    mutableThemeList.value = itemList as ArrayList<ThemeModel>?
                }
            })
        return mutableThemeList
    }

    fun initAlarmData(): LiveData<List<AlarmModel>> {
        compositeDisposable.add(quirkyAlarmDatabase.quirkyDao().getAlarmList().subscribeOn(
            Schedulers.io()
        ).observeOn(
            AndroidSchedulers.mainThread()
        )
            .subscribe { alarmList ->
                mutableAlarmItem.value = alarmList
            })

        return mutableAlarmItem
    }

    fun initDifficultyData(): LiveData<List<DifficultyModel>> {
        compositeDisposable.add(quirkyAlarmDatabase.quirkyDao().getDifficultyList().subscribeOn(
            Schedulers.io()
        )
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { itemList ->
                if (itemList.isEmpty()) {
                    insertDifficultyLevelIntoDb()
                } else {
                    mutableDifficultyLevelList.value = itemList as ArrayList<DifficultyModel>?
                }
            })
        return mutableDifficultyLevelList
    }

    private fun insertDifficultyLevelIntoDb() {
        Single.fromCallable {
            quirkyThemeDao.insertDifficultyLevel(
                getDifficultyData()
            )
        }
            .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe()
    }

    fun updateAlarmStatus(alarmId: Long, alarmStatus: Boolean) {
        compositeDisposable.addAll(
            Single.fromCallable {
                quirkyThemeDao.updateAlarmStatus(alarmStatus, alarmId)
            }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                .subscribe()
        )
    }

    private fun getDifficultyData(): ArrayList<DifficultyModel> {
        val demoList: ArrayList<DifficultyModel> = ArrayList()
        demoList.add(
            DifficultyModel(
                themeId = DIFFICULTY_LABEL_LOW,
                label = "Easy",
                isActive = true,
                mList = converterL.themeItemListToJson(getAllCatItems())
            )
        )
        demoList.add(
            DifficultyModel(
                themeId = DIFFICULTY_LABEL_MEDIUM,
                label = "Medium",
                isActive = false,
                mList = converterL.themeItemListToJson(getAllHamsterItem())
            )
        )
        demoList.add(
            DifficultyModel(
                themeId = DIFFICULTY_LABEL_HIGH,
                label = "Hard",
                isActive = false,
                mList = converterL.themeItemListToJson(getAllPengueItem())
            )
        )

        return demoList
    }

    private fun insertThemeIntoDb() {
        Single.fromCallable {
            quirkyThemeDao.insertTheme(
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
                themeResourceID = R.drawable.cat01,
                themeName = CAT_THEME_NAME,
                isActiveTheme = true,
                mList = converterL.themeItemListToJson(getCatItem())
            )
        )

        demoList.add(
            ThemeModel(
                themeId = HAMSTER_THEME_KEY,
                themeResourceID = R.drawable.hamster01,
                themeName = HAMSTER_THEME_NAME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getHamsterItem())
            )
        )

        demoList.add(
            ThemeModel(
                themeId = PENGU_THEME_KEY,
                themeResourceID = R.drawable.pengu01,
                themeName = PENGUE_THEME_NAME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getPengueItem())
            )
        )

        return demoList
    }

    private fun getCatItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        return demoList
    }

    private fun getAllCatItems(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = true))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        return demoList
    }

    private fun getAllHamsterItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = true))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        return demoList
    }

    private fun getAllPengueItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = true))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        return demoList
    }

    private fun getHamsterItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        return demoList
    }

    private fun getPengueItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        return demoList
    }
}