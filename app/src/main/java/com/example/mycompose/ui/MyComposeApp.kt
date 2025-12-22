package com.example.mycompose.ui

import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.ComponentResearchApp
import com.example.mycompose.data.SelectedApp
import com.example.mycompose.intro_coroutines.ui.IntroCoroutinesApp
import com.example.mycompose.ui.app_theme.MyComposeTheme

@Composable
fun MyComposeApp(initialDrawerValue: DrawerValue = DrawerValue.Closed) {
    val selectedApp: MutableState<SelectedApp> = remember { mutableStateOf(SelectedApp.NotSelected)}

    DrawerMenu(initialDrawerValue, selectedApp) {
        when (selectedApp.value) {
            SelectedApp.NotSelected -> {}
            SelectedApp.ComponentResearchApp -> ComponentResearchApp()
            SelectedApp.IntroCoroutinesApp -> IntroCoroutinesApp()
        }
    }
}

@ThemedPreviews
@Composable
fun MyComposeAppPreview() {
    MyComposeTheme {
        MyComposeApp(DrawerValue.Open)
    }
}
