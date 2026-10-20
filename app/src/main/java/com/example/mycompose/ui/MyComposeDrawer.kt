package com.example.mycompose.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.example.mycompose.R
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.common.HorizontalDividerWithPadding
import com.example.mycompose.data.SelectedApp
import com.example.mycompose.ui.app_theme.MyComposeTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawerMenu(
    initialDrawerValue: DrawerValue = DrawerValue.Closed,
    selectedApp: SelectedApp = SelectedApp.NotSelected,
    onSelectedAppChange: (SelectedApp) -> Unit = {},
    onInfoClick: () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit = {}
) {
    val drawerState = rememberDrawerState(initialValue = initialDrawerValue)
    val coroutineScope = rememberCoroutineScope()

    val topAppBarTitleRes = if (selectedApp == SelectedApp.NotSelected) {
        R.string.app_name
    } else {
        selectedApp.appNameRes
    }

    @Composable
    fun DrawerMenuItem(selectedAppValue: SelectedApp) {
        val onDrawerItemClick = {
            onSelectedAppChange(selectedAppValue)
            coroutineScope.launch { drawerState.close() }
        }

        NavigationDrawerItem(
            label = { Text(stringResource(selectedAppValue.appNameRes)) },
            selected = selectedApp == selectedAppValue,
            onClick = { onDrawerItemClick() },
            // Don't change the background for the selected item.
            // Change the icon and text colors for the selected item as needed.
            colors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = Color.Transparent,
//                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
//                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
    }

    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    DrawerMenuHeader()
                    HorizontalDividerWithPadding()

                    DrawerMenuItem(SelectedApp.NotSelected)
                    DrawerMenuItem(SelectedApp.ListDetailMaterialSceneSnippet)
                    DrawerMenuItem(SelectedApp.ComponentResearchApp)
                    DrawerMenuItem(SelectedApp.IntroCoroutinesApp)
                }
            }
        },
        drawerState = drawerState
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(topAppBarTitleRes)) },
                    navigationIcon = {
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
                    },
                    actions = { TopBarActions(selectedApp, onInfoClick = onInfoClick) }
                )
            }
        ) { innerPadding ->
            content(innerPadding)
        }
    }
}

@Composable
private fun TopBarActions(
    selectedApp: SelectedApp,
    onInfoClick: () -> Unit
) {
    if (selectedApp.infoTextRes > 0) {
        IconButton(onClick = onInfoClick) {
            Icon(Icons.Default.Info, contentDescription = stringResource(R.string.screen_info))
        }
    }
}

@Composable
private fun DrawerMenuHeader() {
    Text(
        stringResource(R.string.select_app),
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center
    )
}

open class DrawerMenuPreviewParameterProvider : PreviewParameterProvider<@Composable () -> Unit> {
    override val values: Sequence<@Composable () -> Unit> = sequenceOf(
        { DrawerMenu(DrawerValue.Closed) },
        { DrawerMenu(DrawerValue.Open) },
        {
            val selectedApp = SelectedApp.ComponentResearchApp
            DrawerMenu(DrawerValue.Open, selectedApp) { }
        }
    )
}

@ThemedPreviews
@Composable
fun DrawerMenuPreview(@PreviewParameter(DrawerMenuPreviewParameterProvider::class) content: @Composable () -> Unit) {
    MyComposeTheme(content = content)
}
