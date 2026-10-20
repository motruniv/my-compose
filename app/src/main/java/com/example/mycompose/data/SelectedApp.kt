package com.example.mycompose.data

import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.example.mycompose.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class SelectedApp(
    @StringRes val appNameRes: Int,
    @StringRes val infoTextRes: Int = 0
) : NavKey {

    @Serializable
    @SerialName("not_selected")
    object NotSelected : SelectedApp(R.string.empty_screen)

    @Serializable
    @SerialName("list_detail_material_scene_snippet")
    object ListDetailMaterialSceneSnippet : SelectedApp(
        appNameRes = R.string.list_detail_material_scene,
        infoTextRes = R.string.android_snippets_info_html
    )

    @Serializable
    @SerialName("component_research_app")
    object ComponentResearchApp : SelectedApp(
        appNameRes = R.string.component_research,
        infoTextRes = R.string.component_research_info_html
    )

    @Serializable
    @SerialName("intro_coroutines_app")
    object IntroCoroutinesApp : SelectedApp(
        appNameRes = R.string.intro_coroutines,
        infoTextRes = R.string.intro_coroutines_info_html
    )
}