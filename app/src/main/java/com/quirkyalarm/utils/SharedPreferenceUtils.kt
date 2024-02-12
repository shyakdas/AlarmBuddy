package com.quirkyalarm.utils

import android.content.Context
import android.content.SharedPreferences
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
open class SharedPreferenceUtils @Inject constructor(context: Context) {
    private val mSharedPreferences: SharedPreferences =
        context.getSharedPreferences("ClipJoyPreference", Context.MODE_PRIVATE)
    private val mSharedPreferencesEditor: SharedPreferences.Editor? = mSharedPreferences.edit()

    /**
     * Stores String value in preference
     *
     * @param key   key of preference
     * @param value value for that key
     */
    fun setValue(key: String?, value: String?) {
        mSharedPreferencesEditor!!.putString(key, value)
        mSharedPreferencesEditor.commit()
    }

    fun setValue(key: String?, value: Set<String?>?) {
        mSharedPreferencesEditor!!.putStringSet(key, value)
        mSharedPreferencesEditor.commit()
    }

    /**
     * Stores int value in preference
     *
     * @param key   key of preference
     * @param value value for that key
     */
    fun setValue(key: String?, value: Int) {
        mSharedPreferencesEditor!!.putInt(key, value)
        mSharedPreferencesEditor.commit()
    }

    /**
     * Stores Double value in String format in preference
     *
     * @param key   key of preference
     * @param value value for that key
     */
    fun setValue(key: String?, value: Double) {
        setValue(key, value.toString())
    }

    /**
     * Stores long value in preference
     *
     * @param key   key of preference
     * @param value value for that key
     */
    fun setValue(key: String?, value: Long) {
        mSharedPreferencesEditor!!.putLong(key, value)
        mSharedPreferencesEditor.commit()
    }

    /**
     * Stores boolean value in preference
     *
     * @param key   key of preference
     * @param value value for that key
     */
    fun setValue(key: String?, value: Boolean) {
        mSharedPreferencesEditor!!.putBoolean(key, value)
        mSharedPreferencesEditor.commit()
    }

    /**
     * Retrieves boolean value from preference
     *
     * @param keyFlag      key of preference
     * @param defaultValue default value if no key found
     */
    fun getBoolanValue(keyFlag: String?, defaultValue: Boolean): Boolean {
        return mSharedPreferences.getBoolean(keyFlag, defaultValue)
    }

    operator fun contains(key: String?): Boolean {
        return mSharedPreferences.contains(key)
    }


    companion object {
        private var mSharedPreferenceUtils: SharedPreferenceUtils? = null
        /**
         * Creates single instance of SharedPreferenceUtils
         *
         * @param context context of Activity or Service
         * @return Returns instance of SharedPreferenceUtils
         */
        @Synchronized
        fun getInstance(context: Context): SharedPreferenceUtils? {
            if (mSharedPreferenceUtils == null) {
                mSharedPreferenceUtils =
                    SharedPreferenceUtils(context.applicationContext)
            }
            return mSharedPreferenceUtils
        }
    }

}