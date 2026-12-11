package com.quirkyalarm.data.local

import android.content.Context
import com.google.gson.Gson
import com.quirkyalarm.data.model.AlarmGameConfigDto

/**
 * Local data source responsible for reading the alarm configuration from local assets.
 *
 * This class handles the retrieval of static configuration data stored in the app's assets folder.
 * Specifically, it reads the `alarmdata.json` file, which contains the full structure of alarm settings,
 * game options, characters, and UI labels needed to build the alarm experience.
 *
 * @param context The application context used to access the assets directory.
 */
class AlarmLocalDataSource(private val context: Context) {

    /**
     * Reads and parses the `alarmdata.json` file from the assets directory.
     *
     * This method opens the JSON file bundled in the app's assets, reads its contents as a string,
     * and uses Gson to deserialize the JSON into a strongly-typed [AlarmGameConfigDto] object.
     *
     * @return [AlarmGameConfigDto] containing the full alarm and game configuration.
     * @throws IOException if the file cannot be read (make sure the file exists in assets).
     * @throws JsonSyntaxException if the JSON is malformed.
     */
    fun getAlarmConfig(): AlarmGameConfigDto {
        // Read the JSON file from assets and parse it into an AlarmGameConfigDto object
        val json = context.assets.open("alarmdata.json")
            .bufferedReader()
            .use { it.readText() }
        // Deserialize the JSON string into an AlarmGameConfigDto object
        return Gson().fromJson(json, AlarmGameConfigDto::class.java)
    }
}
