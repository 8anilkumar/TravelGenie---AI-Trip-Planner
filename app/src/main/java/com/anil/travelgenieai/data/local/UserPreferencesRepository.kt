package com.anil.travelgenieai.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.travelGenieDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "travel_genie_preferences"
)

private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

class UserPreferencesRepository(private val context: Context) {

    val onboardingCompleted: Flow<Boolean> = context.travelGenieDataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.travelGenieDataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED] = completed
        }
    }
}
