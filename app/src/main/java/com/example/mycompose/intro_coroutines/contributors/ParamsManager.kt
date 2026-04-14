package com.example.mycompose.intro_coroutines.contributors

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

val Context.contributorsDataStore: DataStore<Preferences> by preferencesDataStore(name = "contributors_params")

class ParamsManager(private val context: Context) {

    private object Keys {
        val PASSWORD = stringPreferencesKey("password")
        val ORG = stringPreferencesKey("org")
        val VARIANT = stringPreferencesKey("variant")
    }

    /** Saves data (asynchronously via suspend function) */
    suspend fun saveParams(params: Params) {
        context.contributorsDataStore.edit { preferences ->
            preferences[Keys.PASSWORD] = params.password
            preferences[Keys.ORG] = params.org
            preferences[Keys.VARIANT] = params.variant.name
        }
    }

    /** Reads data as Flow */
    val paramsFlow: Flow<Params> = context.contributorsDataStore.data
        .map { preferences ->
            Params(
                password = preferences[Keys.PASSWORD] ?: "",
                org = preferences[Keys.ORG] ?: "kotlin",
                variant = Variant.valueOf(preferences[Keys.VARIANT] ?: Variant.DEFAULT.name)
            )
        }

    /** Gets data once (if Flow is not needed) */
    suspend fun getParamsOnce(): Params = paramsFlow.first()

    /** Removes data */
    suspend fun removeParams() {
        context.contributorsDataStore.edit { preferences ->
            preferences.remove(Keys.PASSWORD)
            preferences.remove(Keys.ORG)
            preferences.remove(Keys.VARIANT)
        }
    }
}