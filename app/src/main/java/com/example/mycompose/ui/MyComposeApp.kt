package com.example.mycompose.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.mycompose.R
import com.example.mycompose.android_snippets._plus.CodeSnippetScreen
import com.example.mycompose.android_snippets.navigation3.scenes.material.MaterialScenesSnippets
import com.example.mycompose.common.core.log
import com.example.mycompose.common.ui.dialogs.InfoDialog
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.ComponentResearchApp
import com.example.mycompose.data.SelectedApp
import com.example.mycompose.intro_coroutines.ui.IntroCoroutinesApp
import com.example.mycompose.ui.app_theme.MyComposeTheme
import kotlinx.serialization.serializer

@Composable
fun rememberMyComposeNavBackStack(vararg elements: SelectedApp): NavBackStack<SelectedApp> {
    return rememberSerializable(serializer = serializer()) {
        NavBackStack(*elements)
    }
}

@Composable
fun MyComposeNavDisplay(backStack: NavBackStack<SelectedApp>) {
    log("backStack: size = ${backStack.size}, last item = ${backStack.lastOrNull()}")

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(), // Add the default decorators for managing scenes and saving state
            rememberViewModelStoreNavEntryDecorator() // Add the view model store decorator
        ),
        entryProvider = { key ->
            when (key) {
                SelectedApp.NotSelected -> NavEntry(key) {}
                SelectedApp.ListDetailMaterialSceneSnippet -> NavEntry(
                    key,
                    metadata = metadata {
                        put(NavDisplay.TransitionKey) {
                            slideInHorizontally(initialOffsetX = { it }) togetherWith ExitTransition.KeepUntilTransitionsFinished
                        }
                        put(NavDisplay.PopTransitionKey) {
                            EnterTransition.None togetherWith slideOutHorizontally(targetOffsetX = { it })
                        }
                        put(NavDisplay.PredictivePopTransitionKey) {
                            EnterTransition.None togetherWith slideOutHorizontally(targetOffsetX = { it })
                        }
                    }
                ) {
                    CodeSnippetScreen(title = stringResource(R.string.list_detail_material_scene)) {
                        MaterialScenesSnippets()
                    }
                }
                SelectedApp.ComponentResearchApp -> NavEntry(key) { ComponentResearchApp() }
                SelectedApp.IntroCoroutinesApp -> NavEntry(key) { IntroCoroutinesApp() }
            }
        }
    )
}

@Composable
fun MyComposeApp(initialDrawerValue: DrawerValue = DrawerValue.Closed) {
    val backStack = rememberMyComposeNavBackStack(SelectedApp.NotSelected)
    val selectedApp = backStack.last()
    var openInfoDialog by rememberSaveable { mutableStateOf(false) }
    log("selectedApp = $selectedApp")

    DrawerMenu(
        initialDrawerValue,
        selectedApp,
        onSelectedAppChange = { selectedApp -> backStack.add(selectedApp) },
        onInfoClick = { openInfoDialog = true }
    ) {
        MyComposeNavDisplay(backStack)
    }

    if (openInfoDialog) {
        InfoDialog(
            infoHtml = stringResource(selectedApp.infoTextRes),
            onDismissRequest = { openInfoDialog = false }
        )
    }
}

@ThemedPreviews
@Composable
fun MyComposeAppPreview() {
    MyComposeTheme {
        MyComposeApp(DrawerValue.Open)
    }
}
