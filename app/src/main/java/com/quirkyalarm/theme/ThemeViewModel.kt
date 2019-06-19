package com.quirkyalarm.theme

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import android.content.Context
import android.support.v4.content.ContextCompat
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.GifTabModel

class ThemeViewModel : BaseViewModel() {

    private var mutableThemeTab = MutableLiveData<ArrayList<GifTabModel>>()

    fun themeTab(context: Context): LiveData<ArrayList<GifTabModel>> {

        val demoList: ArrayList<GifTabModel> = ArrayList()
        demoList.add(GifTabModel(1, R.drawable.cat01, "Cat Preview"))
        demoList.add(GifTabModel(2, R.drawable.hamster01, "Hamster Preview"))
        demoList.add(GifTabModel(3, R.drawable.pengu01, "Pengu Preview"))
        mutableThemeTab.value = demoList
        return mutableThemeTab
    }
}