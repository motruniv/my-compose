package com.example.mycompose.dessertrelease.data

import android.util.Log
import androidx.datastore.core.DataStore
import com.example.mycompose.LOG_TAG
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

class UserChoiceRepository(
    private val userChoiceDataStore: DataStore<UserChoice>
) {
    val releaseFlow: Flow<String?> = userChoiceDataStore.data
        .catch {
            if (it is IOException) {
                Log.e(LOG_TAG, "Error reading user choice.", it)
                emit(UserChoice())
            } else {
                throw it
            }
        }
        .map { choice ->
            choice.release
        }

    suspend fun getRelease(): String? = releaseFlow.first()

    suspend fun setRelease(newRelease: String?) {
        userChoiceDataStore.updateData { it.copy(release = newRelease) }
        Log.i(LOG_TAG, "release = ${getRelease()}")
    }
}