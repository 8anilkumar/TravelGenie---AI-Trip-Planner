package com.anil.travelgenieai.data.local

import android.content.Context
import com.anil.travelgenieai.R
import com.anil.travelgenieai.data.model.DestinationJson
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads [R.raw.popular_destinations] — JSON lives under `app/src/main/res/raw/` (not assets).
 * `imageUrl` in JSON is still a **drawable/mipmap resource name** or an `https://` URL; bitmaps belong in `res/drawable/`.
 */
class PopularDestinationsJsonReader(private val context: Context) {

    suspend fun readPopularDestinations(): List<DestinationJson> = withContext(Dispatchers.IO) {
        context.resources.openRawResource(R.raw.popular_destinations).bufferedReader().use { reader ->
            val json = reader.readText()
            val type = object : TypeToken<List<DestinationJson>>() {}.type
            Gson().fromJson(json, type) ?: emptyList()
        }
    }
}
