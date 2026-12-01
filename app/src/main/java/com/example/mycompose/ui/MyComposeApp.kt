package com.example.mycompose.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.juicetracker.ui.JuiceTrackerApp
import com.example.mycompose.R
import com.example.mycompose.android_snippets._plus.CodeSnippetScreen
import com.example.mycompose.android_snippets.navigation3.scenes.material.MaterialScenesSnippets
import com.example.mycompose.auto_advance_pager.ui.AutoAdvancePagerApp
import com.example.mycompose.common.core.log
import com.example.mycompose.common.ui.dialogs.InfoDialog
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.ComponentResearchApp
import com.example.mycompose.data.SelectedApp
import com.example.mycompose.data.menuSavedStateConfig
import com.example.mycompose.dotlottie.ui.DotLottieApp
import com.example.mycompose.intro_coroutines.ui.IntroCoroutinesApp
import com.example.mycompose.ui.app_theme.MyComposeTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.serializer

@Composable
fun rememberMyComposeNavBackStack(vararg elements: SelectedApp): NavBackStack<SelectedApp> {
    return rememberSerializable(serializer = serializer()) {
        NavBackStack(*elements)
    }
}

@Composable
fun MyComposeNavDisplay(
    backStack: NavBackStack<SelectedApp>,
    contentPadding: PaddingValues
) {
    log("backStack: size = ${backStack.size}, last item = ${backStack.lastOrNull()}")
    if (backStack.isEmpty()) return

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(), // Add the default decorators for managing scenes and saving state
            rememberViewModelStoreNavEntryDecorator() // Add the view model store decorator
        ),
        entryProvider = { key ->
            when (key) {
                SelectedApp.AndroidBasics -> NavEntry(key) {}
                SelectedApp.JuiceTrackerApp -> NavEntry(key) {
                    CodeSnippetScreen(contentPadding = contentPadding) { JuiceTrackerApp() }
                }

                SelectedApp.CodeSnippets -> NavEntry(key) {}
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
                    CodeSnippetScreen(contentPadding = contentPadding) { MaterialScenesSnippets() }
                }
                SelectedApp.AutoAdvancePagerApp -> NavEntry(key) {
                    CodeSnippetScreen(contentPadding = contentPadding) { AutoAdvancePagerApp() }
                }

                SelectedApp.ComponentResearchApp -> NavEntry(key) { ComponentResearchApp(outerPadding = contentPadding) }
                SelectedApp.IntroCoroutinesApp -> NavEntry(key) { IntroCoroutinesApp(contentPadding = contentPadding) }

                SelectedApp.Miscellaneous -> NavEntry(key) {}
                SelectedApp.DotLottieAnimations -> NavEntry(key) {
                    CodeSnippetScreen(contentPadding = contentPadding) { DotLottieApp() }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyComposeApp(initialDrawerValue: DrawerValue = DrawerValue.Closed) {
    val backStack = rememberMyComposeNavBackStack()
    val selectedApp = backStack.lastOrNull()
    var openInfoDialog by rememberSaveable { mutableStateOf(false) }
    log("selectedApp = $selectedApp")

    val drawerState = rememberDrawerState(initialValue = initialDrawerValue)
    val coroutineScope = rememberCoroutineScope()

    val topAppBarTitleRes = selectedApp?.appNameRes ?: R.string.app_name

    DrawerMenu(
        drawerState,
        menuTitle = stringResource(R.string.select_app),
        menuItems = SelectedApp.mainMenuItems,
        menuSavedStateConfig = menuSavedStateConfig,
        selectedMenuItem = selectedApp,
        onDrawerItemClick = { menuItem ->
            backStack.add(menuItem as SelectedApp)
            coroutineScope.launch { drawerState.close() }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(topAppBarTitleRes)) },
                    navigationIcon = { TopBarDrawerButton(drawerState) },
                    actions = { TopBarActions(selectedApp, onInfoClick = { openInfoDialog = true }) }
                )
            }
        ) { contentPadding ->
            MyComposeNavDisplay(backStack, contentPadding)
        }
    }

    if (openInfoDialog) {
        InfoDialog(
            infoHtml = stringResource(selectedApp!!.infoTextRes),
            onDismissRequest = { openInfoDialog = false }
        )
    }
}

@Composable
private fun TopBarDrawerButton(drawerState: DrawerState) {
    val coroutineScope = rememberCoroutineScope()

    IconButton(onClick = {
        coroutineScope.launch {
            if (drawerState.isClosed) {
                drawerState.open()
            } else {
                drawerState.close()
            }
        }
    }) {
        Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.drawer_menu))
    }
}

@Composable
private fun TopBarActions(
    selectedApp: SelectedApp?,
    onInfoClick: () -> Unit
) {
    if (selectedApp != null && selectedApp.infoTextRes > 0) {
        IconButton(onClick = onInfoClick) {
            Icon(Icons.Default.Info, contentDescription = stringResource(R.string.screen_info))
        }
    }
}

open class DrawerValuePreviewParameterProvider : PreviewParameterProvider<DrawerValue> {
    override val values: Sequence<DrawerValue> = sequenceOf(
        DrawerValue.Closed, DrawerValue.Open
    )
}

@ThemedPreviews
@Composable
fun MyComposeAppPreview(@PreviewParameter(DrawerValuePreviewParameterProvider::class) drawerValue: DrawerValue) {
    MyComposeTheme {
        MyComposeApp(drawerValue)
    }
}
