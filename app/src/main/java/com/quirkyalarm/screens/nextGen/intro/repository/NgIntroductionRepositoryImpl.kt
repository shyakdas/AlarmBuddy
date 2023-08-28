package com.quirkyalarm.screens.nextGen.intro.repository

import com.quirkyalarm.R
import com.quirkyalarm.base.BaseRepository
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import javax.inject.Inject

/**
 * Implementation of the NgIntroductionRepository interface that interacts with the data access object (dao).
 * This class extends BaseRepository, providing common repository functionality, and implements the NgIntroductionRepository interface.
 * It is responsible for handling data operations related to introducing NG (Next Generation) concepts.
 * @param dao The data access object (QuirkyDao) used to perform database operations.
 */
class NgIntroductionRepositoryImpl @Inject constructor(private val dao: QuirkyDao) : BaseRepository(), NgIntroductionRepository {

    /**
     * Initializes theme data by inserting theme list data into the database using the provided data access object (dao).
     * This function is responsible for populating the database with theme-related data using the `dao` parameter.
     * It utilizes the `getThemeListData` function along with the `ConverterUtils` to retrieve and convert theme list data.
     * The converted data is then inserted into the database.
     */
    override suspend fun initThemeData() {
        dao.insertTheme(getThemeListData(ConverterUtils()))
    }

    /**
     * Initializes difficult data by inserting difficulty level data into the database using the provided data access object (dao).
     * This function is responsible for populating the database with difficulty level-related data using the `dao` parameter.
     * It uses the `getDifficultyData` function along with the `ConverterUtils` to retrieve and convert difficulty level data.
     * The converted data is then inserted into the database.
     */
    override suspend fun initDifficultData() {
        dao.insertDifficultyLevel(
            getDifficultyData(ConverterUtils())
        )
    }

    /**
     * Creates and returns a list of themeList ThemeModel objects.
     * This function generates a list of themeList themes, each represented by a ThemeModel instance.
     * Each ThemeModel includes information such as theme ID, theme resource ID (drawable), theme name,
     * theme activation status, and a converted JSON representation of the theme's item list.
     * @param converterL A ConverterUtils instance used for converting theme item lists to JSON.
     * @return An ArrayList of ThemeModel objects representing themeList themes.
     */
    private fun getThemeListData(converterL: ConverterUtils): ArrayList<ThemeModel> {
        // Initialize an ArrayList to hold the themeList ThemeModel objects
        val themeList: ArrayList<ThemeModel> = ArrayList()

        // Create a ThemeModel for the "Kitty" theme
        themeList.add(
            ThemeModel(
                themeId = QuirkyAlarmConstant.KITTY_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_kitty,
                themeName = QuirkyAlarmConstant.KITTY_THEME,
                isActiveTheme = true,
                mList = converterL.themeItemListToJson(getKittyItem())
            )
        )

        // Create a ThemeModel for the "FuFu" theme
        themeList.add(
            ThemeModel(
                themeId = QuirkyAlarmConstant.FUFU_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_fufu,
                themeName = QuirkyAlarmConstant.FUFU_THEME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getFuFuItem())
            )
        )

        // Create a ThemeModel for the "Frosty" theme
        themeList.add(
            ThemeModel(
                themeId = QuirkyAlarmConstant.FROSTY_THEME_KEY,
                themeResourceID = R.drawable.ic_thumb_frosty,
                themeName = QuirkyAlarmConstant.FROSTY_THEME,
                isActiveTheme = false,
                mList = converterL.themeItemListToJson(getFrostyItem())
            )
        )
        return themeList
    }

    /**
     * Generates and returns a list of ThemeItemModel objects for the "Kitty" theme.
     * This function creates a list of ThemeItemModel instances that represent different items
     * within the "Kitty" theme. Each ThemeItemModel includes information such as the resource ID
     * of the theme item's drawable and the item's activation status.
     * @return A List of ThemeItemModel objects representing items in the "Kitty" theme.
     */
    private fun getKittyItem(): List<ThemeItemModel> {
        // Initialize an ArrayList to hold the ThemeItemModel objects
        val kittyItemList: ArrayList<ThemeItemModel> = ArrayList()
        // Add ThemeItemModel instances with resource IDs and activation statuses
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))

        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))

        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        // Return the List containing the ThemeItemModel objects for the "Kitty" theme
        return kittyItemList
    }

    /**
     * Generates and returns a list of ThemeItemModel objects for the "FuFu" theme.
     * This function creates a list of ThemeItemModel instances that represent different items
     * within the "FuFu" theme. Each ThemeItemModel includes information such as the resource ID
     * of the theme item's drawable and the item's activation status.
     * @return A List of ThemeItemModel objects representing items in the "FuFu" theme.
     */
    private fun getFuFuItem(): List<ThemeItemModel> {
        // Initialize an ArrayList to hold the ThemeItemModel objects
        val fufuItemList: ArrayList<ThemeItemModel> = ArrayList()
        // Add ThemeItemModel instances with resource IDs and activation statuses
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))

        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))

        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        // Return the List containing the ThemeItemModel objects for the "FuFu" theme
        return fufuItemList
    }

    /**
     * Generates and returns a list of ThemeItemModel objects for the "Frosty" theme.
     *
     * This function creates a list of ThemeItemModel instances that represent different items
     * within the "Frosty" theme. Each ThemeItemModel includes information such as the resource ID
     * of the theme item's drawable and the item's activation status.
     *
     * @return A List of ThemeItemModel objects representing items in the "Frosty" theme.
     */
    private fun getFrostyItem(): List<ThemeItemModel> {
        // Initialize an ArrayList to hold the ThemeItemModel objects
        val frostyItemList: ArrayList<ThemeItemModel> = ArrayList()
        // Add ThemeItemModel instances with resource IDs and activation statuses
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))

        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))

        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        // Return the List containing the ThemeItemModel objects for the "Frosty" theme
        return frostyItemList
    }

    /**
     * Creates and returns a list of difficultyDataList DifficultyModel objects.
     *
     * This function generates a list of difficultyDataList difficulty levels, each represented by a DifficultyModel instance.
     * Each DifficultyModel includes information such as difficulty ID, label, activation status, and a converted
     * JSON representation of the theme's item list.
     *
     * @param converterL A ConverterUtils instance used for converting theme item lists to JSON.
     * @return An ArrayList of DifficultyModel objects representing difficultyDataList difficulty levels.
     */
    private fun getDifficultyData(converterL: ConverterUtils): ArrayList<DifficultyModel> {
        // Initialize an ArrayList to hold the difficultyDataList DifficultyModel objects
        val difficultyDataList: ArrayList<DifficultyModel> = ArrayList()
        // Create a DifficultyModel for the "Low" difficulty level
        difficultyDataList.add(
            DifficultyModel(
                difficultyId = QuirkyAlarmConstant.DIFFICULTY_LABEL_LOW,
                label = QuirkyAlarmConstant.EASY,
                isActive = true,
                mList = converterL.themeItemListToJson(getAllKittyItems())
            )
        )
        // Create a DifficultyModel for the "Medium" difficulty level
        difficultyDataList.add(
            DifficultyModel(
                difficultyId = QuirkyAlarmConstant.DIFFICULTY_LABEL_MEDIUM,
                label = QuirkyAlarmConstant.MEDIUM,
                isActive = false,
                mList = converterL.themeItemListToJson(getAllFuFuItem())
            )
        )
        // Create a DifficultyModel for the "High" difficulty level
        difficultyDataList.add(
            DifficultyModel(
                difficultyId = QuirkyAlarmConstant.DIFFICULTY_LABEL_HIGH,
                label = QuirkyAlarmConstant.HARD,
                isActive = false,
                mList = converterL.themeItemListToJson(getAllFrostyItem())
            )
        )
        // Return the ArrayList containing the difficultyDataList DifficultyModel objects
        return difficultyDataList
    }

    /**
     * Generates and returns a list of ThemeItemModel objects representing all items in the "Kitty" theme.
     * This function creates a list of ThemeItemModel instances that represent all available items within the "Kitty" theme.
     * Each ThemeItemModel includes information such as the resource ID of the theme item's drawable and the item's activation status.
     * @return A List of ThemeItemModel objects representing all items in the "Kitty" theme.
     */
    private fun getAllKittyItems(): List<ThemeItemModel> {
        // Initialize an ArrayList to hold the ThemeItemModel objects
        val kittyItemList: ArrayList<ThemeItemModel> = ArrayList()
        // Add ThemeItemModel instances with resource IDs and activation statuses
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))

        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))

        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))

        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))

        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))

        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty03, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))

        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty02, isActiveTheme = false))
        kittyItemList.add(ThemeItemModel(themeResourceID = R.drawable.kitty01, isActiveTheme = false))
        // Return the List containing the ThemeItemModel objects for the "Kitty" theme
        return kittyItemList
    }

    /**
     * Generates and returns a list of ThemeItemModel objects representing all items in the "FuFu" theme.
     * This function creates a list of ThemeItemModel instances that represent all available items within the "FuFu" theme.
     * Each ThemeItemModel includes information such as the resource ID of the theme item's drawable and the item's activation status.
     * @return A List of ThemeItemModel objects representing all items in the "FuFu" theme.
     */
    private fun getAllFuFuItem(): List<ThemeItemModel> {
        // Initialize an ArrayList to hold the ThemeItemModel objects
        val fufuItemList: ArrayList<ThemeItemModel> = ArrayList()
        // Add ThemeItemModel instances with resource IDs and activation statuses
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))

        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))

        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))

        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))

        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))

        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu03, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))

        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu02, isActiveTheme = false))
        fufuItemList.add(ThemeItemModel(themeResourceID = R.drawable.fufu01, isActiveTheme = false))
        // Return the List containing the ThemeItemModel objects for the "FuFu" theme
        return fufuItemList
    }

    /**
     * Generates and returns a list of ThemeItemModel objects representing all items in the "Frosty" theme.
     * This function creates a list of ThemeItemModel instances that represent all available items within the "Frosty" theme.
     * Each ThemeItemModel includes information such as the resource ID of the theme item's drawable and the item's activation status.
     * @return A List of ThemeItemModel objects representing all items in the "Frosty" theme.
     */
    private fun getAllFrostyItem(): List<ThemeItemModel> {
        // Initialize an ArrayList to hold the ThemeItemModel objects
        val frostyItemList: ArrayList<ThemeItemModel> = ArrayList()
        // Add ThemeItemModel instances with resource IDs and activation statuses
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))

        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))

        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))

        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))

        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))

        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty03, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))

        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty01, isActiveTheme = false))
        frostyItemList.add(ThemeItemModel(themeResourceID = R.drawable.frosty02, isActiveTheme = false))
        // Return the List containing the ThemeItemModel objects for the "Frosty" theme
        return frostyItemList
    }
}