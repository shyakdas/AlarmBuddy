package com.quirkyalarm.base

import androidx.lifecycle.ViewModel
import com.quirkyalarm.utils.ConverterUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
open class BaseViewModel @Inject constructor() : ViewModel() {
    protected var themeConverter: ConverterUtils = ConverterUtils()

}