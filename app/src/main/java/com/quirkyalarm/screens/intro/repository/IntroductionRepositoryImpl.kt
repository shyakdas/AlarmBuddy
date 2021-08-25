package com.quirkyalarm.screens.intro.repository

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseRepository
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import javax.inject.Inject

class IntroductionRepositoryImpl @Inject constructor(private val dao: QuirkyDao) : BaseRepository(),
    IntroductionRepository {

    override suspend fun initThemeData() {
        // TODO Need to change the dataStructure to add data into database, Preferred way is JSON
        dao.insertTheme(getThemeListData(ConverterUtils()))
    }

    override suspend fun initDifficultData() {
        // TODO Need to change the dataStructure to add data into database, Preferred way is JSON
        dao.insertDifficultyLevel(
            getDifficultyData(ConverterUtils())
        )
    }

    override suspend fun addRepeatData() {
        // TODO Need to add repeat data
    }

    override suspend fun addSnoozeData() {
        // TODO need to add snooze data
    }

    private fun getThemeListData(converterL: ConverterUtils): ArrayList<ThemeModel> {
        val demoList: ArrayList<ThemeModel> = ArrayList()
        demoList.add(
            ThemeModel(
                themeId = QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_kitty_party,
                themeName = QuirkyAlarmConstant.KITTY_PARTY_THEME,
                isActiveTheme = true,
                mList = converterL.themeItemListToJson(getCatItem())
            )
        )

        demoList.add(
            ThemeModel(
                themeId = QuirkyAlarmConstant.HAMSTER_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_hamster,
                themeName = QuirkyAlarmConstant.WORKOUT_HAM_THEME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getHamsterItem())
            )
        )

        demoList.add(
            ThemeModel(
                themeId = QuirkyAlarmConstant.PENGU_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_pengu,
                themeName = QuirkyAlarmConstant.HAPPY_PENGU_THEME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getPengueItem())
            )
        )
        return demoList
    }

    private fun getCatItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        return demoList
    }

    private fun getHamsterItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        return demoList
    }

    private fun getPengueItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        return demoList
    }

    private fun getDifficultyData(converterL: ConverterUtils): ArrayList<DifficultyModel> {
        val demoList: ArrayList<DifficultyModel> = ArrayList()
        demoList.add(
            DifficultyModel(
                difficultyId = QuirkyAlarmConstant.DIFFICULTY_LABEL_LOW,
                label = QuirkyAlarmConstant.EASY,
                isActive = true,
                mList = converterL.themeItemListToJson(getAllCatItems())
            )
        )
        demoList.add(
            DifficultyModel(
                difficultyId = QuirkyAlarmConstant.DIFFICULTY_LABEL_MEDIUM,
                label = QuirkyAlarmConstant.MEDIUM,
                isActive = false,
                mList = converterL.themeItemListToJson(getAllHamsterItem())
            )
        )
        demoList.add(
            DifficultyModel(
                difficultyId = QuirkyAlarmConstant.DIFFICULTY_LABEL_HIGH,
                label = QuirkyAlarmConstant.HARD,
                isActive = false,
                mList = converterL.themeItemListToJson(getAllPengueItem())
            )
        )

        return demoList
    }

    private fun getAllCatItems(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.cat01, isActiveTheme = false))
        return demoList
    }

    private fun getAllHamsterItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.hamster01, isActiveTheme = false))
        return demoList
    }

    private fun getAllPengueItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.pengu02, isActiveTheme = false))
        return demoList
    }

}