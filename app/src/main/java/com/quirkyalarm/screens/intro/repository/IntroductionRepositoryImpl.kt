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
                themeId = QuirkyAlarmConstant.KITTY_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_kitty,
                themeName = QuirkyAlarmConstant.KITTY_THEME,
                isActiveTheme = true,
                mList = converterL.themeItemListToJson(getKittyItem())
            )
        )

        demoList.add(
            ThemeModel(
                themeId = QuirkyAlarmConstant.FUFU_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_fufu,
                themeName = QuirkyAlarmConstant.FUFU_THEME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getFuFuItem())
            )
        )

        demoList.add(
            ThemeModel(
                themeId = QuirkyAlarmConstant.FROSTY_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_frosty,
                themeName = QuirkyAlarmConstant.FROSTY_THEME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getFrostyItem())
            )
        )
        return demoList
    }

    private fun getKittyItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        return demoList
    }

    private fun getFuFuItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        return demoList
    }

    private fun getFrostyItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        return demoList
    }

    private fun getDifficultyData(converterL: ConverterUtils): ArrayList<DifficultyModel> {
        val demoList: ArrayList<DifficultyModel> = ArrayList()
        demoList.add(
            DifficultyModel(
                difficultyId = QuirkyAlarmConstant.DIFFICULTY_LABEL_LOW,
                label = QuirkyAlarmConstant.EASY,
                isActive = true,
                mList = converterL.themeItemListToJson(getAllKittyItems())
            )
        )
        demoList.add(
            DifficultyModel(
                difficultyId = QuirkyAlarmConstant.DIFFICULTY_LABEL_MEDIUM,
                label = QuirkyAlarmConstant.MEDIUM,
                isActive = false,
                mList = converterL.themeItemListToJson(getAllFuFuItem())
            )
        )
        demoList.add(
            DifficultyModel(
                difficultyId = QuirkyAlarmConstant.DIFFICULTY_LABEL_HIGH,
                label = QuirkyAlarmConstant.HARD,
                isActive = false,
                mList = converterL.themeItemListToJson(getAllFrostyItem())
            )
        )

        return demoList
    }

    private fun getAllKittyItems(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        return demoList
    }

    private fun getAllFuFuItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        return demoList
    }

    private fun getAllFrostyItem(): List<ThemeItemModel> {
        val demoList: ArrayList<ThemeItemModel> = ArrayList()
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))

        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        demoList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        return demoList
    }

}