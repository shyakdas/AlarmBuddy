package com.quirkyalarm.theme

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import android.content.Context
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.GifTab

class ThemeViewModel : BaseViewModel() {

    private var mutableThemeTab = MutableLiveData<ArrayList<GifTab>>()

    fun themeTab(): LiveData<ArrayList<GifTab>> {

        val demoList: ArrayList<GifTab> = ArrayList()
        demoList.add(GifTab(1, R.drawable.cat01, "Cat Preview"))
        demoList.add(GifTab(2, R.drawable.hamster01, "Hamster Preview"))
        demoList.add(GifTab(3, R.drawable.pengu01, "Pengu Preview"))
        mutableThemeTab.value = demoList
        return mutableThemeTab
    }



}