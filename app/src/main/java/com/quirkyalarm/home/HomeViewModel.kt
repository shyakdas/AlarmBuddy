package com.quirkyalarm.home

import android.app.Application
import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.AlarmModel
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

    fun alarmList(): LiveData<List<AlarmModel>> {
        return mutableAlarmItem
    }

    fun saveTheme(): LiveData<List<ThemeModel>> {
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

    private fun insertThemeIntoDb() {
        Single.fromCallable {
            quirkyThemeDao.insertTheme(
                ThemeModel(101, R.drawable.cat01, "Cat Preview", true),
                ThemeModel(102, R.drawable.hamster01, "Hamster Preview", false),
                ThemeModel(103, R.drawable.pengu01, "Pengu Preview", false)
            )
        }
            .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe()
    }
}