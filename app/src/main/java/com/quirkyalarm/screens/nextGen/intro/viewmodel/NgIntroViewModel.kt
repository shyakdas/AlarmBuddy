package com.quirkyalarm.screens.nextGen.intro.viewmodel

import androidx.lifecycle.viewModelScope
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.screens.nextGen.intro.repository.NgIntroductionRepositoryImpl
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.SharedPreferenceUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel class for the NgIntro flow, using Hilt for dependency injection.
 */
@HiltViewModel
class NgIntroViewModel @Inject constructor(private val sharedPreferenceUtils: SharedPreferenceUtils, private val ngIntroductionRepositoryImpl: NgIntroductionRepositoryImpl) : BaseViewModel() {

    /**
     * Updates the first-time user value in shared preferences.
     * @param newValue The new value for the first-time user status.
     */
    fun updateFirstTimeUserValue(newValue: Boolean) {
        viewModelScope.launch {
            saveThemeDataIntoLocalDataBase()
            saveDifficultyDataIntoLocalDataBase()
        }
        sharedPreferenceUtils.setValue(ConstantsAndStatics.FIRST_TIME_USER, newValue)
    }

    /**
     * Saves theme data into the local database using a background thread.
     */
    private suspend fun saveThemeDataIntoLocalDataBase() {
        viewModelScope.launch(Dispatchers.IO) {
            ngIntroductionRepositoryImpl.initThemeData()
        }.join() // Wait for the data insertion to complete
    }

    /**
     * Saves difficulty data into the local database using a background thread.
     */
    private suspend fun saveDifficultyDataIntoLocalDataBase() {
        viewModelScope.launch(Dispatchers.IO) {
            ngIntroductionRepositoryImpl.initDifficultData()
        }.join() // Wait for the data insertion to complete
    }
}