package com.example.mycompose

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.dessertrelease.data.UserPreferencesRepository
import com.example.mycompose.dessertrelease.data.UserSettingsSerializer
import com.example.mycompose.dessertrelease.data.UserSettingsRepository

private const val LAYOUT_PREFERENCE_NAME = "layout_preferences"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = LAYOUT_PREFERENCE_NAME
)

private val Context.userSettingsDataStore: DataStore<UserSettings> by dataStore(
    fileName = "user_settings.pb",
    serializer = UserSettingsSerializer
)

interface AppContainer {
    val userPreferencesRepository: UserPreferencesRepository
    val userSettingsRepository: UserSettingsRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }

    override val userSettingsRepository: UserSettingsRepository by lazy {
        UserSettingsRepository(context.userSettingsDataStore)
    }
}