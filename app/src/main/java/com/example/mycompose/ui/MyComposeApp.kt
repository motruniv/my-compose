package com.example.mycompose.ui

import android.annotation.SuppressLint
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.mycompose.common.core.log
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.ComponentResearchApp
import com.example.mycompose.data.SelectedApp
import com.example.mycompose.intro_coroutines.ui.IntroCoroutinesApp
import com.example.mycompose.ui.app_theme.MyComposeTheme

@Composable
fun MyComposeNavDisplay(backStack: SnapshotStateList<SelectedApp>) {
    log("backStack: size = ${backStack.size}, last item = ${backStack.lastOrNull()}")

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                SelectedApp.NotSelected -> NavEntry(key) {}
                SelectedApp.ComponentResearchApp -> NavEntry(key) { ComponentResearchApp() }
                SelectedApp.IntroCoroutinesApp -> NavEntry(key) { IntroCoroutinesApp() }
            }
        }
    )
}

@SuppressLint("UnrememberedMutableState")
@Composable
fun MyComposeApp(initialDrawerValue: DrawerValue = DrawerValue.Closed) {
    val backStack = remember { mutableStateListOf(SelectedApp.NotSelected) } // FIXME: Use rememberNavBackStack() for backStack
    val selectedApp = backStack.last()
    log("selectedApp = $selectedApp")

    DrawerMenu(
        initialDrawerValue,
        mutableStateOf(selectedApp), // FIXME: Don't use mutableStateOf() here
        onSelectedAppChange = { selectedApp -> backStack.add(selectedApp) }
    ) {
        MyComposeNavDisplay(backStack)
    }
}

@ThemedPreviews
@Composable
fun MyComposeAppPreview() {
    MyComposeTheme {
        MyComposeApp(DrawerValue.Open)
    }
}
