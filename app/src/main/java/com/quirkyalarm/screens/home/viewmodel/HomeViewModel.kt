package com.quirkyalarm.screens.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.QuirkyAlarmApplication
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.screens.base.viewmodel.BaseViewModel
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers


class HomeViewModel : BaseViewModel() {
    private var mutableAlarmItem = MutableLiveData<List<AlarmModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase? =
        QuirkyAlarmDatabase.getAppDatabase(QuirkyAlarmApplication.applicationContext())
    private var quirkyThemeDao: QuirkyDao? = quirkyAlarmDatabase?.quirkyDao()
    private var compositeDisposable = CompositeDisposable()
    var fireBaseRemoteData = MutableLiveData<Int>()

    fun initAlarmData(): LiveData<List<AlarmModel>> {
        quirkyAlarmDatabase?.quirkyDao()?.getAlarmList()?.subscribeOn(Schedulers.io())?.observeOn(
            AndroidSchedulers.mainThread()
        )?.subscribe { alarmList ->
            mutableAlarmItem.value = alarmList
        }?.let { compositeDisposable.add(it) }

        return mutableAlarmItem
    }

    fun updateAlarmStatus(alarmId: Long, alarmStatus: Boolean) {
        compositeDisposable.addAll(
            Single.fromCallable {
                quirkyThemeDao?.updateAlarmStatus(alarmStatus, alarmId)
            }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                .subscribe()
        )
    }
}