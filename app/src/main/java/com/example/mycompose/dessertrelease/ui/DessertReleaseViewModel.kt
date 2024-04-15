/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.dessertrelease.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mycompose.MyComposeApplication
import com.example.dessertrelease.data.UserPreferencesRepository
import com.example.mycompose.LOG_TAG
import com.example.mycompose.R
import com.example.mycompose.dessertrelease.data.UserChoiceRepository
import com.example.mycompose.dessertrelease.data.UserSettingsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

/*
 * View model of Dessert Release components
 */
class DessertReleaseViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val userSettingsRepository: UserSettingsRepository,
    private val userChoiceRepository: UserChoiceRepository
) : ViewModel() {
    private val isLinearLayoutInit = runBlocking { userPreferencesRepository.isLinearLayout.first() }
    private val releaseInit = runBlocking { userChoiceRepository.getRelease() }

    init {
        Log.i(LOG_TAG, "isLinearLayoutInit = $isLinearLayoutInit, releaseInit = $releaseInit")
    }

    // UI states access for various [DessertReleaseUiState]
    val uiState: StateFlow<DessertReleaseUiState> = combine(
        userPreferencesRepository.isLinearLayout,
        userChoiceRepository.releaseFlow
    ) { isLinearLayout, release ->
        DessertReleaseUiState(isLinearLayout = isLinearLayout, release = release)
    }.stateIn(
        scope = viewModelScope,
        // Flow is set to emits value for when app is on the foreground
        // 5 seconds stop delay is added to ensure it flows continuously
        // for cases such as configuration change
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DessertReleaseUiState(isLinearLayout = isLinearLayoutInit, release = releaseInit)
    )

    /*
     * [selectLayout] change the layout and icons accordingly and
     * save the selection in DataStore through [userPreferencesRepository]
     */
    fun selectLayout(isLinearLayout: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.saveLayoutPreference(isLinearLayout)
            userSettingsRepository.incrementCounter()
        }
    }

    fun selectRelease(release: String?) {
        viewModelScope.launch {
            userChoiceRepository.setRelease(release)
            userSettingsRepository.incrementCounter()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as MyComposeApplication)
                DessertReleaseViewModel(
                    application.container.userPreferencesRepository,
                    application.container.userSettingsRepository,
                    application.container.userChoiceRepository
                )
            }
        }
    }
}

/*
 * Data class containing various UI States for Dessert Release screens
 */
data class DessertReleaseUiState(
    val isLinearLayout: Boolean = true,
    val toggleContentDescription: Int =
        if (isLinearLayout) R.string.grid_layout_toggle else R.string.linear_layout_toggle,
    val toggleIcon: Int =
        if (isLinearLayout) R.drawable.ic_grid_layout else R.drawable.ic_linear_layout,
    val release: String? = null
)
