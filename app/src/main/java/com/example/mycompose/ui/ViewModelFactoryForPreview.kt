package com.example.mycompose.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mycompose.intro_coroutines.ui.GitHubContributorsViewModel
import com.example.mycompose.intro_coroutines.ui.GitHubContributorsViewModelForPreview

class ViewModelFactoryForPreview : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(GitHubContributorsViewModel::class.java) -> {
                GitHubContributorsViewModelForPreview() as T
            }

            // Add here other application ViewModels for preview

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}