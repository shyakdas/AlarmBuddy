package com.quirkyalarm.screens.theme.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.QuirkyAlarmApplication
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.screens.base.viewmodel.BaseViewModel
import com.quirkyalarm.screens.theme.repository.ThemeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.collections.ArrayList

@HiltViewModel
open class ThemeViewModel @Inject constructor(private val themeRepository: ThemeRepository) :
    BaseViewModel() {

    private var mutableThemeItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var mutableDifficultyItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase =
        QuirkyAlarmDatabase.getAppDatabase(QuirkyAlarmApplication.applicationContext())!!
    private var compositeDisposable: CompositeDisposable = CompositeDisposable()
    var mutableIsAlarmOff = MutableLiveData<Boolean>()
    var mutableSnoozeAlarm = MutableLiveData<Boolean>()

    fun getThemeItemData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        viewModelScope.launch(Dispatchers.IO) {
            val themeData = themeRepository.getThemeData(themeId = themeId)
            withContext(Dispatchers.Main) {
                // TODO Need to change the way to get theme itemModel
                val itemList: ArrayList<ThemeItemModel> =
                    themeConverter.jsonToThemeItemList(themeData[0].mList) as ArrayList<ThemeItemModel>
                mutableThemeItemData.postValue(itemList)
            }
        }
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

    fun setTurnOffAlarm(isTurnOff: Boolean) {
        mutableIsAlarmOff.value = isTurnOff
    }

    fun setSnoozeAlarm(isSnoozeOff: Boolean) {
        mutableSnoozeAlarm.value = isSnoozeOff
    }
}