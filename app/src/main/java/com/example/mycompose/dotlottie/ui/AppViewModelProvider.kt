package com.example.mycompose.dotlottie.ui

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mycompose.dotlottie.ui.home.HomeViewModel
import com.example.mycompose.utils.application

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(application().container.lottieAnimationRepository)
        }
    }
}
