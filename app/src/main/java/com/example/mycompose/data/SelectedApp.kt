package com.example.mycompose.data

import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.example.mycompose.R

enum class SelectedApp(@StringRes val appNameRes: Int) : NavKey {
    NotSelected(R.string.empty_screen),
    ListDetailMaterialSceneSnippet(R.string.list_detail_material_scene),
    ComponentResearchApp(R.string.component_research),
    IntroCoroutinesApp(R.string.intro_coroutines)
}