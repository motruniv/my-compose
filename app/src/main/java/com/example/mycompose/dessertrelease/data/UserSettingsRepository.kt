package com.example.mycompose.dessertrelease.data

import android.util.Log
import androidx.datastore.core.DataStore
import com.example.mycompose.LOG_TAG
import com.example.mycompose.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

class UserSettingsRepository(
    private val userSettingsDataStore: DataStore<UserSettings>
) {
    val clickCounterFlow: Flow<Int> = userSettingsDataStore.data
        .catch {
            if (it is IOException) {
                Log.e(LOG_TAG, "Error reading user settings.", it)
                emit(UserSettings.getDefaultInstance())
            } else {
                throw it
            }
        }
        .map { settings ->
            // The clickCounter property is generated from the proto schema.
            settings.clickCounter
        }

    suspend fun incrementCounter() {
        userSettingsDataStore.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setClickCounter(currentSettings.clickCounter + 1)
                .build()
        }

        logCurrentCounter()
    }

    suspend fun resetCounter() {
        userSettingsDataStore.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setClickCounter(0)
                .build()
        }

        logCurrentCounter()
    }

    suspend fun resetSettings() {
        userSettingsDataStore.updateData { UserSettings.getDefaultInstance() }
        logCurrentCounter()
    }

    private suspend fun logCurrentCounter() {
        Log.i(LOG_TAG, "counter = ${clickCounterFlow.first()}")
    }
}