package com.quirkyalarm.model

import android.os.Parcel
import android.os.Parcelable

class AlarmItemModel : Parcelable {

    var mAlarmTime: String? = null

    var mAlarmRepeatDays: String? = null

    var mAlarmLabel: String? = null

    var mAlarmStatus: Boolean? = null


    constructor(alarm_time: String, alarm_repeat_days: String, alarm_label: String, alarm_status: Boolean?) {
        this.mAlarmTime = alarm_time
        this.mAlarmRepeatDays = alarm_repeat_days
        this.mAlarmLabel = alarm_label
        this.mAlarmStatus = alarm_status
    }

    protected constructor(`in`: Parcel) {
        mAlarmTime = `in`.readString()
        mAlarmRepeatDays = `in`.readString()
        mAlarmLabel = `in`.readString()
        val tmpAlarmStatus = `in`.readByte()
        mAlarmStatus = if (tmpAlarmStatus.toInt() == 0) null else tmpAlarmStatus.toInt() == 1
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(mAlarmTime)
        dest.writeString(mAlarmRepeatDays)
        dest.writeString(mAlarmLabel)
        dest.writeByte((if (mAlarmStatus == null) 0 else if (mAlarmStatus as Boolean) 1 else 2).toByte())
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<AlarmItemModel> = object : Parcelable.Creator<AlarmItemModel> {
            override fun createFromParcel(`in`: Parcel): AlarmItemModel {
                return AlarmItemModel(`in`)
            }

            override fun newArray(size: Int): Array<AlarmItemModel?> {
                return arrayOfNulls(size)
            }
        }
    }
}
