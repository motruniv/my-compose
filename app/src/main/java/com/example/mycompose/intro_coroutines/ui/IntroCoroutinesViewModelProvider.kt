package com.example.mycompose.intro_coroutines.ui

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mycompose.utils.application

object IntroCoroutinesViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            GitHubContributorsViewModel(application())
        }
    }
}