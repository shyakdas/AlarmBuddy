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
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGU_THEME_KEY
import com.quirkyalarm.utils.ThemeItemConverter
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.Consumer
import io.reactivex.schedulers.Schedulers

open class ThemeViewModel(application: Application) : BaseViewModel(application) {
    private var mutableThemeItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var mutableDifficultyItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase =
        QuirkyAlarmDatabase.getAppDatabase(application)!!
    private var quirkyDao: QuirkyDao = quirkyAlarmDatabase.quirkyDao()
    private var compositeDisposable: CompositeDisposable = CompositeDisposable()
    private var themeConverter: ThemeItemConverter = ThemeItemConverter()


    fun getThemeItemData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        compositeDisposable.add(quirkyAlarmDatabase.quirkyDao().getThemeItem(themeId).subscribeOn(
            Schedulers.io()
        )
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { item ->
                val itemList: ArrayList<ThemeItemModel> =
                    themeConverter.jsonToList(item.mList) as ArrayList<ThemeItemModel>
                mutableThemeItemData.value = itemList
            })
        return mutableThemeItemData
    }

    fun getDifficultyData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        compositeDisposable.add(
            quirkyAlarmDatabase.quirkyDao().getDifficultyItem(themeId).subscribeOn(
                Schedulers.io()
            ).observeOn(AndroidSchedulers.mainThread())
                .subscribe { item ->
                    val itemList: List<ThemeItemModel> =
                        themeConverter.jsonToList(item.mList) as ArrayList<ThemeItemModel>
                    mutableDifficultyItemData.value = itemList as ArrayList<ThemeItemModel>
                }
        )
        return mutableDifficultyItemData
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

    fun themeDifficulty(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {

        val demoList: ArrayList<ThemeItemModel> = ArrayList()

        when (themeId) {
            CAT_THEME_KEY -> {
                demoList.add(ThemeItemModel(R.drawable.cat01))
                demoList.add(ThemeItemModel(R.drawable.cat02))
                demoList.add(ThemeItemModel(R.drawable.cat03))
                demoList.add(ThemeItemModel(R.drawable.cat01))
                demoList.add(ThemeItemModel(R.drawable.cat02))
                demoList.add(ThemeItemModel(R.drawable.cat03))
                demoList.add(ThemeItemModel(R.drawable.cat01))
                demoList.add(ThemeItemModel(R.drawable.cat02))
                demoList.add(ThemeItemModel(R.drawable.cat03))
            }

            HAMSTER_THEME_KEY -> {
                demoList.add(ThemeItemModel(R.drawable.hamster01))
                demoList.add(ThemeItemModel(R.drawable.hamster02))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
                demoList.add(ThemeItemModel(R.drawable.hamster01))
                demoList.add(ThemeItemModel(R.drawable.hamster02))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
                demoList.add(ThemeItemModel(R.drawable.hamster01))
                demoList.add(ThemeItemModel(R.drawable.hamster02))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
                demoList.add(ThemeItemModel(R.drawable.hamster03))
            }

            PENGU_THEME_KEY -> {
                demoList.add(ThemeItemModel(R.drawable.pengu01))
                demoList.add(ThemeItemModel(R.drawable.pengu02))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu01))
                demoList.add(ThemeItemModel(R.drawable.pengu02))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu01))
                demoList.add(ThemeItemModel(R.drawable.pengu02))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
                demoList.add(ThemeItemModel(R.drawable.pengu03))
            }
        }
        mutableThemeItemData.value = demoList
        return mutableThemeItemData
    }
}
