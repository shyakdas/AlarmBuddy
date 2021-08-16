package com.quirkyalarm.screens.theme.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.screens.base.viewmodel.BaseViewModel
import com.quirkyalarm.screens.theme.repository.ThemeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
open class ThemeViewModel @Inject constructor(private val themeRepository: ThemeRepository) :
    BaseViewModel() {

    private var mutableThemeItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    var mutableIsAlarmOff = MutableLiveData<Boolean>()
    var mutableSnoozeAlarm = MutableLiveData<Boolean>()

    fun getThemeItemData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        viewModelScope.launch(Dispatchers.IO) {
            val themeData = themeRepository.getThemeData(themeId = themeId)
            withContext(Dispatchers.Main) {
                val itemList: ArrayList<ThemeItemModel> =
                    themeConverter.jsonToThemeItemList(themeData[0].mList) as ArrayList<ThemeItemModel>
                mutableThemeItemData.postValue(itemList)
            }
        }
        return mutableThemeItemData
    }

    fun setTurnOffAlarm(isTurnOff: Boolean) {
        mutableIsAlarmOff.value = isTurnOff
    }

    fun setSnoozeAlarm(isSnoozeOff: Boolean) {
        mutableSnoozeAlarm.value = isSnoozeOff
    }
}