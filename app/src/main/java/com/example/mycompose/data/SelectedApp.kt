package com.example.mycompose.data

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.mycompose.R
import com.example.mycompose.ui.model.NavMenuItem
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
sealed class SelectedApp(
    @StringRes val appNameRes: Int,
    @StringRes val infoTextRes: Int = 0
) : NavMenuItem, NavKey {

    @Composable
    override fun getItemName(): String = stringResource(appNameRes)

    @Serializable
    object AndroidBasics : SelectedApp(R.string.android_basics) {
        override fun getSubmenuItems(): List<SelectedApp> = listOf(
            JuiceTrackerApp,
            BluromaticScreen,
            DessertReleaseApp,
            InventoryApp,
            MarsPhotosApp,
            RaceTrackerApp,
            ReplyApp,
            CupcakeApp,
            UnscrambleScreen,
            WoofApp,
            AffirmationsGridApp,
            AffirmationsApp,
            TipCalculatorScreen,
            LemonadeApp,
            DiceRollerApp,
            QuadrantScreen,
            GreetingScreen
        )
    }

    //region Android Basics

    @Serializable
    sealed class AndroidBasicsSubitem(@StringRes val nameRes: Int) : SelectedApp(
        appNameRes = nameRes,
        infoTextRes = R.string.android_basics_info_html
    )

    @Serializable
    object JuiceTrackerApp : AndroidBasicsSubitem(R.string.juice_tracker)

    @Serializable
    object BluromaticScreen : AndroidBasicsSubitem(R.string.bluromatic)

    @Serializable
    object DessertReleaseApp : AndroidBasicsSubitem(R.string.dessert_release)

    @Serializable
    object InventoryApp : AndroidBasicsSubitem(R.string.inventory)

    @Serializable
    object MarsPhotosApp : AndroidBasicsSubitem(R.string.mars_photos)

    @Serializable
    object RaceTrackerApp : AndroidBasicsSubitem(R.string.race_tracker)

    @Serializable
    object ReplyApp : AndroidBasicsSubitem(R.string.reply_app)

    @Serializable
    object CupcakeApp : AndroidBasicsSubitem(R.string.cupcake)

    @Serializable
    object UnscrambleScreen : AndroidBasicsSubitem(R.string.unscramble)

    @Serializable
    object WoofApp : AndroidBasicsSubitem(R.string.woof)

    @Serializable
    object AffirmationsGridApp : AndroidBasicsSubitem(R.string.affirmations_grid)

    @Serializable
    object AffirmationsApp : AndroidBasicsSubitem(R.string.affirmations)

    @Serializable
    object TipCalculatorScreen : AndroidBasicsSubitem(R.string.tip_calculator)

    @Serializable
    object LemonadeApp : AndroidBasicsSubitem(R.string.lemonade)

    @Serializable
    object DiceRollerApp : AndroidBasicsSubitem(R.string.dice_roller)

    @Serializable
    object QuadrantScreen : AndroidBasicsSubitem(R.string.quadrant)

    @Serializable
    object GreetingScreen : AndroidBasicsSubitem(R.string.greeting)

    //endregion

    @Serializable
    object CodeSnippets : SelectedApp(R.string.code_snippets) {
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
    object Miscellaneous : SelectedApp(R.string.miscellaneous) {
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
        val mainMenuItems: List<SelectedApp> = listOf(
            AndroidBasics,
            CodeSnippets,
            ComponentResearchApp,
            IntroCoroutinesApp,
            Miscellaneous
        )
    }
}

@OptIn(ExperimentalSerializationApi::class)
val menuSavedStateConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavMenuItem::class) {
            subclassesOfSealed<SelectedApp>()
        }
    }
}
