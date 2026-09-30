package com.example.mycompose.data

import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.example.mycompose.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class SelectedApp(@StringRes val appNameRes: Int) : NavKey {

    @Serializable
    @SerialName("not_selected")
    object NotSelected : SelectedApp(R.string.empty_screen)

    @Serializable
    @SerialName("list_detail_material_scene_snippet")
    object ListDetailMaterialSceneSnippet : SelectedApp(R.string.list_detail_material_scene)

    @Serializable
    @SerialName("component_research_app")
    object ComponentResearchApp : SelectedApp(R.string.component_research)

    @Serializable
    @SerialName("intro_coroutines_app")
    object IntroCoroutinesApp : SelectedApp(R.string.intro_coroutines)
}