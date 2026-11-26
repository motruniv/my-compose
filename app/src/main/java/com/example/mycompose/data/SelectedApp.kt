package com.example.mycompose.data

import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.example.mycompose.R
import com.example.mycompose.ui.NavMenuItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class SelectedApp(
    @StringRes val appNameRes: Int,
    @StringRes val infoTextRes: Int = 0
) : NavMenuItem.NavMenuItemResource(appNameRes), NavKey {

    @Serializable
    object AndroidBasics : SelectedApp(R.string.android_basics), NavMenuItem.Submenu {
        override fun getSubmenuItems(): List<SelectedApp> = listOf(
            JuiceTrackerApp
        )
    }

    //region Android Basics

    @Serializable
    object JuiceTrackerApp : SelectedApp(
        appNameRes = R.string.juice_tracker,
        infoTextRes = R.string.android_basics_info_html
    )

    //endregion

    @Serializable
    object CodeSnippets : SelectedApp(R.string.code_snippets), NavMenuItem.Submenu {
        override fun getSubmenuItems(): List<SelectedApp> = listOf(
            ListDetailMaterialSceneSnippet,
            AutoAdvancePagerApp
        )
    }

    //region Code Snippets

    @Serializable
    @SerialName("list_detail_material_scene_snippet")
    object ListDetailMaterialSceneSnippet : SelectedApp(
        appNameRes = R.string.list_detail_material_scene,
        infoTextRes = R.string.android_snippets_info_html
    )

    @Serializable
    object AutoAdvancePagerApp : SelectedApp(
        appNameRes = R.string.auto_advance_pager,
        infoTextRes = R.string.android_snippets_info_html
    )

    //endregion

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

    @Serializable
    object Miscellaneous : SelectedApp(R.string.miscellaneous), NavMenuItem.Submenu {
        override fun getSubmenuItems(): List<SelectedApp> = listOf(
            DotLottieAnimations
        )
    }

    //region Miscellaneous

    @Serializable
    object DotLottieAnimations : SelectedApp(
        appNameRes = R.string.dotlottie_animations,
        infoTextRes = R.string.miscellaneous_info_html
    )

    //endregion

    companion object {
        fun getMainMenuItems(): List<SelectedApp> = listOf(
            AndroidBasics,
            CodeSnippets,
            ComponentResearchApp,
            IntroCoroutinesApp,
            Miscellaneous
        )
    }
}