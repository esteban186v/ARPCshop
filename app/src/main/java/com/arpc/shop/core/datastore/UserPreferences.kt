package com.arpc.shop.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    companion object {
        val TEST_KEY = stringPreferencesKey("test_key")
    }

    val testPreference: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TEST_KEY]
    }

    suspend fun saveTestPreference(value: String) {
        context.dataStore.edit { preferences ->
            preferences[TEST_KEY] = value
        }
    }
}
