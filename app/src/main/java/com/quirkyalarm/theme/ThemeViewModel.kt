package com.quirkyalarm.theme

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.utils.ConverterUtils
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.Consumer
import io.reactivex.schedulers.Schedulers

open class ThemeViewModel(application: Application) : BaseViewModel(application) {
    private var mutableThemeItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var mutableDifficultyItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase =
        QuirkyAlarmDatabase.getAppDatabase(application)!!
    private var quirkyDao: QuirkyDao = quirkyAlarmDatabase.quirkyDao()
    private var compositeDisposable: CompositeDisposable = CompositeDisposable()
    private var themeConverter: ConverterUtils = ConverterUtils()
    var mutableIsAlarmOff = MutableLiveData<Boolean>()
    var mutableSnoozeAlarm = MutableLiveData<Boolean>()

    fun getThemeItemData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        compositeDisposable.add(quirkyAlarmDatabase.quirkyDao().getThemeItem(themeId).subscribeOn(
            Schedulers.io()
        )
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { item ->
                val itemList: ArrayList<ThemeItemModel> =
                    themeConverter.jsonToThemeItemList(item.mList) as ArrayList<ThemeItemModel>
                mutableThemeItemData.value = itemList
            })
        return mutableThemeItemData
    }

    fun getDifficultyData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        compositeDisposable.add(
            quirkyAlarmDatabase.quirkyDao().getDifficultyItem(themeId).subscribeOn(
                Schedulers.io()
            ).observeOn(AndroidSchedulers.mainThread())
                .subscribe { item ->
                    val itemList: List<ThemeItemModel> =
                        themeConverter.jsonToThemeItemList(item.mList) as ArrayList<ThemeItemModel>
                    mutableDifficultyItemData.value = itemList as ArrayList<ThemeItemModel>
                }
        )
        return mutableDifficultyItemData
    }


    fun activatedDifficultyLevel(mThemeList: ArrayList<DifficultyModel>, themeId: Int) {
        mThemeList.forEach {
            if (it.difficultyId == themeId) {
                Single.fromCallable {
                    quirkyDao.updateDifficultyLevel(isActive = true, difficultyId = themeId)
                }
                    .subscribeOn(Schedulers.io())
                    .subscribe()
            } else {
                Single.fromCallable {
                    quirkyDao.updateDifficultyLevel(
                        isActive = false,
                        difficultyId = it.difficultyId
                    )
                }
                    .subscribeOn(Schedulers.io())
                    .subscribe(Consumer {
                    })
            }
        }
    }

    fun setTurnOffAlarm(isTurnOff: Boolean) {
        mutableIsAlarmOff.value = isTurnOff
    }

    fun setSnoozeAlarm(isSnoozeOff: Boolean) {
        mutableSnoozeAlarm.value = isSnoozeOff
    }
}