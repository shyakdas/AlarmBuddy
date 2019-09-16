package com.quirkyalarm.theme

import android.app.Application
import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import android.util.Log
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.model.ThemeModel
import io.reactivex.Single
import io.reactivex.functions.Consumer
import io.reactivex.schedulers.Schedulers

open class ThemeViewModel(application: Application) : BaseViewModel(application) {
    private var mutableGifTheme = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase =
        QuirkyAlarmDatabase.getAppDatabase(application)!!
    private var quirkyDao: QuirkyDao = quirkyAlarmDatabase.quirkyDao()

    fun theme(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {

        val demoList: ArrayList<ThemeItemModel> = ArrayList()

        when (themeId) {
            101 -> {
                demoList.add(ThemeItemModel(1, R.drawable.cat01))
                demoList.add(ThemeItemModel(2, R.drawable.cat02))
                demoList.add(ThemeItemModel(3, R.drawable.cat03))
                demoList.add(ThemeItemModel(4, R.drawable.cat01))
                demoList.add(ThemeItemModel(5, R.drawable.cat02))
                demoList.add(ThemeItemModel(6, R.drawable.cat03))
                demoList.add(ThemeItemModel(7, R.drawable.cat01))
                demoList.add(ThemeItemModel(8, R.drawable.cat02))
                demoList.add(ThemeItemModel(9, R.drawable.cat03))
            }

            102 -> {
                demoList.add(ThemeItemModel(1, R.drawable.hamster01))
                demoList.add(ThemeItemModel(2, R.drawable.hamster02))
                demoList.add(ThemeItemModel(3, R.drawable.hamster03))
                demoList.add(ThemeItemModel(4, R.drawable.hamster01))
                demoList.add(ThemeItemModel(5, R.drawable.hamster02))
                demoList.add(ThemeItemModel(6, R.drawable.hamster03))
                demoList.add(ThemeItemModel(7, R.drawable.hamster01))
                demoList.add(ThemeItemModel(8, R.drawable.hamster02))
                demoList.add(ThemeItemModel(9, R.drawable.hamster03))
            }

            103 -> {
                demoList.add(ThemeItemModel(1, R.drawable.pengu01))
                demoList.add(ThemeItemModel(2, R.drawable.pengu02))
                demoList.add(ThemeItemModel(3, R.drawable.pengu03))
                demoList.add(ThemeItemModel(4, R.drawable.pengu01))
                demoList.add(ThemeItemModel(5, R.drawable.pengu02))
                demoList.add(ThemeItemModel(6, R.drawable.pengu03))
                demoList.add(ThemeItemModel(7, R.drawable.pengu01))
                demoList.add(ThemeItemModel(8, R.drawable.pengu02))
                demoList.add(ThemeItemModel(9, R.drawable.pengu03))
            }
        }
        mutableGifTheme.value = demoList
        return mutableGifTheme
    }


    fun themeDifficulty(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {

        val demoList: ArrayList<ThemeItemModel> = ArrayList()

        when (themeId) {
            101 -> {
                demoList.add(ThemeItemModel(1, R.drawable.cat01))
                demoList.add(ThemeItemModel(2, R.drawable.cat02))
                demoList.add(ThemeItemModel(3, R.drawable.cat03))
                demoList.add(ThemeItemModel(4, R.drawable.cat01))
                demoList.add(ThemeItemModel(5, R.drawable.cat02))
                demoList.add(ThemeItemModel(6, R.drawable.cat03))
                demoList.add(ThemeItemModel(7, R.drawable.cat01))
                demoList.add(ThemeItemModel(8, R.drawable.cat02))
                demoList.add(ThemeItemModel(9, R.drawable.cat03))
            }

            102 -> {
                demoList.add(ThemeItemModel(1, R.drawable.hamster01))
                demoList.add(ThemeItemModel(2, R.drawable.hamster02))
                demoList.add(ThemeItemModel(3, R.drawable.hamster03))
                demoList.add(ThemeItemModel(4, R.drawable.hamster01))
                demoList.add(ThemeItemModel(5, R.drawable.hamster02))
                demoList.add(ThemeItemModel(6, R.drawable.hamster03))
                demoList.add(ThemeItemModel(7, R.drawable.hamster01))
                demoList.add(ThemeItemModel(8, R.drawable.hamster02))
                demoList.add(ThemeItemModel(9, R.drawable.hamster03))
                demoList.add(ThemeItemModel(10, R.drawable.hamster03))
                demoList.add(ThemeItemModel(11, R.drawable.hamster03))
                demoList.add(ThemeItemModel(12, R.drawable.hamster03))
                demoList.add(ThemeItemModel(13, R.drawable.hamster03))
                demoList.add(ThemeItemModel(14, R.drawable.hamster03))
                demoList.add(ThemeItemModel(15, R.drawable.hamster03))
                demoList.add(ThemeItemModel(16, R.drawable.hamster03))
            }

            103 -> {
                demoList.add(ThemeItemModel(1, R.drawable.pengu01))
                demoList.add(ThemeItemModel(2, R.drawable.pengu02))
                demoList.add(ThemeItemModel(3, R.drawable.pengu03))
                demoList.add(ThemeItemModel(4, R.drawable.pengu01))
                demoList.add(ThemeItemModel(5, R.drawable.pengu02))
                demoList.add(ThemeItemModel(6, R.drawable.pengu03))
                demoList.add(ThemeItemModel(7, R.drawable.pengu01))
                demoList.add(ThemeItemModel(8, R.drawable.pengu02))
                demoList.add(ThemeItemModel(9, R.drawable.pengu03))
                demoList.add(ThemeItemModel(10, R.drawable.pengu03))
                demoList.add(ThemeItemModel(11, R.drawable.pengu03))
                demoList.add(ThemeItemModel(12, R.drawable.pengu03))
                demoList.add(ThemeItemModel(13, R.drawable.pengu03))
                demoList.add(ThemeItemModel(14, R.drawable.pengu03))
                demoList.add(ThemeItemModel(15, R.drawable.pengu03))
                demoList.add(ThemeItemModel(16, R.drawable.pengu03))
                demoList.add(ThemeItemModel(17, R.drawable.pengu03))
                demoList.add(ThemeItemModel(18, R.drawable.pengu03))
                demoList.add(ThemeItemModel(19, R.drawable.pengu03))
                demoList.add(ThemeItemModel(20, R.drawable.pengu03))
            }
        }
        mutableGifTheme.value = demoList
        return mutableGifTheme
    }

    fun activatedTheme(mThemeList: ArrayList<ThemeModel>, themeId: Int) {

        mThemeList.forEach {
            if (it.themeId == themeId) {
                Single.fromCallable {
                    quirkyDao.updateTheme(isActive = true, themeId = themeId)
                }
                    .subscribeOn(Schedulers.io())
                    .subscribe()
            } else {
                Single.fromCallable {
                    quirkyDao.updateTheme(isActive = false, themeId = it.themeId)
                }
                    .subscribeOn(Schedulers.io())
                    .subscribe(Consumer {
                        Log.e("tag", "abc")
                    })
            }
        }
    }


    fun activatedDifficultyLevel(mThemeList: ArrayList<DifficultyModel>, themeId: Int) {

        mThemeList.forEach {
            if (it.themeId == themeId) {
                Single.fromCallable {
                    quirkyDao.updateDifficultyLevel(isActive = true, themeId = themeId)
                }
                    .subscribeOn(Schedulers.io())
                    .subscribe()
            } else {
                Single.fromCallable {
                    quirkyDao.updateDifficultyLevel(isActive = false, themeId = it.themeId)
                }
                    .subscribeOn(Schedulers.io())
                    .subscribe(Consumer {
                        Log.e("tag", "abc")
                    })
            }
        }
    }
}
