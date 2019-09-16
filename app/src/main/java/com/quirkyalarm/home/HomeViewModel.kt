package com.quirkyalarm.home

import android.app.Application
import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers

class HomeViewModel(application: Application) : BaseViewModel(application) {
    private var mutableAlarmItem = MutableLiveData<List<AlarmModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase =
        QuirkyAlarmDatabase.getAppDatabase(getApplication())!!
    private var quirkyThemeDao: QuirkyDao = quirkyAlarmDatabase.quirkyDao()
    private var mutableThemeList = MutableLiveData<List<ThemeModel>>()
    private var compositeDisposable = CompositeDisposable()
    private val mutableDiffcultyLevelList = MutableLiveData<List<DifficultyModel>>()

    fun alarmList(): LiveData<List<AlarmModel>> {
        return mutableAlarmItem
    }

    fun initThemeData(): LiveData<List<ThemeModel>> {
        compositeDisposable.add(quirkyAlarmDatabase.quirkyDao().getThemeList().subscribeOn(
            Schedulers.io()
        )
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { itemList ->
                if (itemList.isEmpty()) {
                    insertThemeIntoDb()
                } else {
                    mutableThemeList.value = itemList as ArrayList<ThemeModel>?
                }
            })
        return mutableThemeList
    }

    fun initDifficultyData(): LiveData<List<DifficultyModel>> {
        compositeDisposable.add(quirkyAlarmDatabase.quirkyDao().getDifficultyList().subscribeOn(
            Schedulers.io()
        )
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { itemList ->
                if (itemList.isEmpty()) {
                    insertDifficultyLevelIntoDb()
                } else {
                    mutableDiffcultyLevelList.value = itemList as ArrayList<DifficultyModel>?
                }
            })
        return mutableDiffcultyLevelList
    }


    private fun insertThemeIntoDb() {
        Single.fromCallable {
            quirkyThemeDao.insertTheme(
                ThemeModel(
                    themeId = 101,
                    themeResourceID = R.drawable.cat01,
                    themeName = "Cat Preview",
                    isActiveTheme = true
                ),
                ThemeModel(
                    themeId = 102,
                    themeResourceID = R.drawable.hamster01,
                    themeName = "Hamster Preview",
                    isActiveTheme = false
                ),
                ThemeModel(
                    themeId = 103,
                    themeResourceID = R.drawable.pengu01,
                    themeName = "Pengu Preview",
                    isActiveTheme = false
                )
            )
        }
            .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe()
    }

    private fun insertDifficultyLevelIntoDb() {
        Single.fromCallable {
            quirkyThemeDao.insertDifficultyLevel(
                DifficultyModel(themeId = 101, label = "Easy", isActive = true),
                DifficultyModel(themeId = 102, label = "Medium", isActive = false),
                DifficultyModel(themeId = 103, label = "Hard", isActive = false)
            )
        }
            .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe()
    }
}