package com.example.mycompose.android_snippets.navigation3.scenes.material

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class MaterialScenesSnippetsViewModel : ViewModel() {

    var profile by mutableStateOf(Profile(""))
        private set

    fun updateProfile(value: Profile) {
        profile = value
    }
}