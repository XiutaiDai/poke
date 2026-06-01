package com.xiutai.pokequiz.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.xiutai.pokequiz.core.common.AppConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = AppConstants.WelcomePreferenceName)

class AppPreferences(
    private val context: Context
) {
    private val welcomeSeenKey = booleanPreferencesKey(AppConstants.WelcomeSeenKey)

    val shouldShowWelcome: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[welcomeSeenKey] != true
    }

    suspend fun markWelcomeSeen() {
        context.dataStore.edit { preferences ->
            preferences[welcomeSeenKey] = true
        }
    }
}