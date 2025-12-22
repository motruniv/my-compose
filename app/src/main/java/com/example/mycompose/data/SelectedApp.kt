package com.example.mycompose.data

import androidx.annotation.StringRes
import com.example.mycompose.R

enum class SelectedApp(@StringRes val appNameRes: Int) {
    NotSelected(R.string.empty_screen),
    ComponentResearchApp(R.string.component_research),
    IntroCoroutinesApp(R.string.intro_coroutines)
}