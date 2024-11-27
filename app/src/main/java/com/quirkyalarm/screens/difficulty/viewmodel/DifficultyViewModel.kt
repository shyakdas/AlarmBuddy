package com.quirkyalarm.screens.difficulty.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.screens.difficulty.repository.DifficultyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class DifficultyViewModel @Inject constructor(private val difficultyRepository: DifficultyRepository) :
    BaseViewModel() {

    private var mutableThemeItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private val mutableDifficultyLevelList = MutableLiveData<List<DifficultyModel>>()

    fun getDifficultyData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        viewModelScope.launch(Dispatchers.IO) {
            val themeData = difficultyRepository.getDifficultyData(difficultyId = themeId)
            withContext(Dispatchers.Main) {
                val itemList: ArrayList<ThemeItemModel> =
                    baseConverter.jsonToThemeItemList(themeData[0].mList) as ArrayList<ThemeItemModel>
                mutableThemeItemData.postValue(itemList)
            }
        }
        return mutableThemeItemData
    }

    fun getDifficultyStateList(): LiveData<List<DifficultyModel>> {
        viewModelScope.launch(Dispatchers.IO) {
            val stateData = difficultyRepository.getDifficultyState()
            withContext(Dispatchers.Main) {
                mutableDifficultyLevelList.value = stateData
            }
        }
        return mutableDifficultyLevelList
    }
}