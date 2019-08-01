package com.quirkyalarm.theme

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.DifficultyLabel
import com.quirkyalarm.model.GifTab
import com.quirkyalarm.model.GifTheme

class ThemeViewModel : BaseViewModel() {

    private var mutableThemeTab = MutableLiveData<ArrayList<GifTab>>()
    private var mutableGifTheme = MutableLiveData<ArrayList<GifTheme>>()
    private var mutableDifficultyTab = MutableLiveData<ArrayList<DifficultyLabel>>()

    fun themeTab(): LiveData<ArrayList<GifTab>> {
        val demoList: ArrayList<GifTab> = ArrayList()
        demoList.add(GifTab(101, R.drawable.cat01, "Cat Preview", true))
        demoList.add(GifTab(102, R.drawable.hamster01, "Hamster Preview", false))
        demoList.add(GifTab(103, R.drawable.pengu01, "Pengu Preview", false))
        mutableThemeTab.value = demoList
        return mutableThemeTab
    }

    fun difficultylabel(): LiveData<ArrayList<DifficultyLabel>> {
        val demoList: ArrayList<DifficultyLabel> = ArrayList()
        demoList.add(DifficultyLabel(101, "Easy"))
        demoList.add(DifficultyLabel(102, "Medium"))
        demoList.add(DifficultyLabel(103, "Hard"))
        mutableDifficultyTab.value = demoList
        return mutableDifficultyTab
    }

    fun theme(themeId: Int): LiveData<ArrayList<GifTheme>> {

        val demoList: ArrayList<GifTheme> = ArrayList()

        when (themeId) {
            101 -> {
                demoList.add(GifTheme(1, R.drawable.cat01))
                demoList.add(GifTheme(2, R.drawable.cat02))
                demoList.add(GifTheme(3, R.drawable.cat03))
                demoList.add(GifTheme(4, R.drawable.cat01))
                demoList.add(GifTheme(5, R.drawable.cat02))
                demoList.add(GifTheme(6, R.drawable.cat03))
                demoList.add(GifTheme(7, R.drawable.cat01))
                demoList.add(GifTheme(8, R.drawable.cat02))
                demoList.add(GifTheme(9, R.drawable.cat03))
            }

            102 -> {
                demoList.add(GifTheme(1, R.drawable.hamster01))
                demoList.add(GifTheme(2, R.drawable.hamster02))
                demoList.add(GifTheme(3, R.drawable.hamster03))
                demoList.add(GifTheme(4, R.drawable.hamster01))
                demoList.add(GifTheme(5, R.drawable.hamster02))
                demoList.add(GifTheme(6, R.drawable.hamster03))
                demoList.add(GifTheme(7, R.drawable.hamster01))
                demoList.add(GifTheme(8, R.drawable.hamster02))
                demoList.add(GifTheme(9, R.drawable.hamster03))
            }

            103 -> {
                demoList.add(GifTheme(1, R.drawable.pengu01))
                demoList.add(GifTheme(2, R.drawable.pengu02))
                demoList.add(GifTheme(3, R.drawable.pengu03))
                demoList.add(GifTheme(4, R.drawable.pengu01))
                demoList.add(GifTheme(5, R.drawable.pengu02))
                demoList.add(GifTheme(6, R.drawable.pengu03))
                demoList.add(GifTheme(7, R.drawable.pengu01))
                demoList.add(GifTheme(8, R.drawable.pengu02))
                demoList.add(GifTheme(9, R.drawable.pengu03))
            }
        }
        mutableGifTheme.value = demoList
        return mutableGifTheme
    }


    fun themeDifficulty(themeId: Int): LiveData<ArrayList<GifTheme>> {

        val demoList: ArrayList<GifTheme> = ArrayList()

        when (themeId) {
            101 -> {
                demoList.add(GifTheme(1, R.drawable.cat01))
                demoList.add(GifTheme(2, R.drawable.cat02))
                demoList.add(GifTheme(3, R.drawable.cat03))
                demoList.add(GifTheme(4, R.drawable.cat01))
                demoList.add(GifTheme(5, R.drawable.cat02))
                demoList.add(GifTheme(6, R.drawable.cat03))
                demoList.add(GifTheme(7, R.drawable.cat01))
                demoList.add(GifTheme(8, R.drawable.cat02))
                demoList.add(GifTheme(9, R.drawable.cat03))
                demoList.add(GifTheme(10, R.drawable.cat03))
                demoList.add(GifTheme(11, R.drawable.cat03))
                demoList.add(GifTheme(12, R.drawable.cat03))
                demoList.add(GifTheme(13, R.drawable.cat03))
                demoList.add(GifTheme(14, R.drawable.cat03))
                demoList.add(GifTheme(15, R.drawable.cat03))
                demoList.add(GifTheme(16, R.drawable.cat03))
                demoList.add(GifTheme(17, R.drawable.cat03))
                demoList.add(GifTheme(18, R.drawable.cat03))
                demoList.add(GifTheme(19, R.drawable.cat03))
                demoList.add(GifTheme(20, R.drawable.cat03))

            }

            102 -> {
                demoList.add(GifTheme(1, R.drawable.hamster01))
                demoList.add(GifTheme(2, R.drawable.hamster02))
                demoList.add(GifTheme(3, R.drawable.hamster03))
                demoList.add(GifTheme(4, R.drawable.hamster01))
                demoList.add(GifTheme(5, R.drawable.hamster02))
                demoList.add(GifTheme(6, R.drawable.hamster03))
                demoList.add(GifTheme(7, R.drawable.hamster01))
                demoList.add(GifTheme(8, R.drawable.hamster02))
                demoList.add(GifTheme(9, R.drawable.hamster03))
                demoList.add(GifTheme(10, R.drawable.hamster03))
                demoList.add(GifTheme(11, R.drawable.hamster03))
                demoList.add(GifTheme(12, R.drawable.hamster03))
                demoList.add(GifTheme(13, R.drawable.hamster03))
                demoList.add(GifTheme(14, R.drawable.hamster03))
                demoList.add(GifTheme(15, R.drawable.hamster03))
                demoList.add(GifTheme(16, R.drawable.hamster03))
                demoList.add(GifTheme(17, R.drawable.hamster03))
                demoList.add(GifTheme(18, R.drawable.hamster03))
                demoList.add(GifTheme(19, R.drawable.hamster03))
                demoList.add(GifTheme(20, R.drawable.hamster03))

            }

            103 -> {
                demoList.add(GifTheme(1, R.drawable.pengu01))
                demoList.add(GifTheme(2, R.drawable.pengu02))
                demoList.add(GifTheme(3, R.drawable.pengu03))
                demoList.add(GifTheme(4, R.drawable.pengu01))
                demoList.add(GifTheme(5, R.drawable.pengu02))
                demoList.add(GifTheme(6, R.drawable.pengu03))
                demoList.add(GifTheme(7, R.drawable.pengu01))
                demoList.add(GifTheme(8, R.drawable.pengu02))
                demoList.add(GifTheme(9, R.drawable.pengu03))
                demoList.add(GifTheme(10, R.drawable.pengu03))
                demoList.add(GifTheme(11, R.drawable.pengu03))
                demoList.add(GifTheme(12, R.drawable.pengu03))
                demoList.add(GifTheme(13, R.drawable.pengu03))
                demoList.add(GifTheme(14, R.drawable.pengu03))
                demoList.add(GifTheme(15, R.drawable.pengu03))
                demoList.add(GifTheme(16, R.drawable.pengu03))
                demoList.add(GifTheme(17, R.drawable.pengu03))
                demoList.add(GifTheme(18, R.drawable.pengu03))
                demoList.add(GifTheme(19, R.drawable.pengu03))
                demoList.add(GifTheme(20, R.drawable.pengu03))
            }
        }
        mutableGifTheme.value = demoList
        return mutableGifTheme
    }
}