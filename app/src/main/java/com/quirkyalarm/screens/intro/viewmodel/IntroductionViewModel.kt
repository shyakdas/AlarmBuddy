package com.quirkyalarm.screens.intro.viewmodel

import androidx.lifecycle.viewModelScope
import com.quirkyalarm.screens.base.viewmodel.BaseViewModel
import com.quirkyalarm.screens.intro.repository.IntroductionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IntroductionViewModel @Inject constructor(private val introductionRepository: IntroductionRepository) :
    BaseViewModel() {

    /**
     * This method will save all the theme data
     */
    fun saveTheme() {
        viewModelScope.launch(Dispatchers.IO) {
            introductionRepository.initThemeData()
        }
    }

    /**
     * This method will save all the difficulty data
     */
    fun saveDifficulty() {
        viewModelScope.launch(Dispatchers.IO) {
            introductionRepository.initDifficultData()
        }
    }
}