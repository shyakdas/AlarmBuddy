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
        demoList.add(GifTabModel(1, ContextCompat.getDrawable(context, R.drawable.cat01), "Cat"))
        demoList.add(GifTabModel(2, ContextCompat.getDrawable(context, R.drawable.hamster01), "Hamster"))
        demoList.add(GifTabModel(3, ContextCompat.getDrawable(context, R.drawable.pengu01), "Pengu"))
        mutableThemeTab.value = demoList
        return mutableThemeTab
    }
}