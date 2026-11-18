package com.example.mycompose.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.example.mycompose.R
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.common.HorizontalDividerWithPadding
import com.example.mycompose.data.SelectedApp
import com.example.mycompose.ui.app_theme.MyComposeTheme

@Composable
fun DrawerMenu(
    drawerState: DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed),
    menuItems: List<SelectedApp> = listOf(),
    selectedApp: SelectedApp = SelectedApp.NotSelected,
    onDrawerItemClick: (SelectedApp) -> Unit = {},
    content: @Composable () -> Unit = {}
) {

    val menuBackStack = rememberSaveable(
        saver = listSaver(
            save = { stateList -> stateList.toList() },  // Convert SnapshotStateList to a regular List for saving
            restore = { restoredList -> restoredList.toMutableStateList() } // Restore back to SnapshotStateList
        )
    ) { mutableStateListOf(menuItems) }

    @Composable
    fun DrawerMenuItem(selectedAppValue: SelectedApp) {
        NavigationDrawerItem(
            label = { Text(stringResource(selectedAppValue.appNameRes)) },
            selected = selectedApp == selectedAppValue,
            onClick = {
                if (selectedAppValue is SelectedApp.Submenu) {
                    menuBackStack.add(selectedAppValue.getSubmenuItems())
                } else {
                    onDrawerItemClick(selectedAppValue)
                }
            },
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
                    val onPreviousMenu: (() -> Unit)? = if (menuBackStack.size > 1) {
                        { menuBackStack.removeAt(menuBackStack.lastIndex) }
                    } else null

                    DrawerMenuHeader(onPreviousMenu)
                    HorizontalDividerWithPadding()

                    menuBackStack.last().forEach { DrawerMenuItem(it) }
                }
            }
        },
        drawerState = drawerState,
        content = content
    )
}

@Composable
private fun DrawerMenuHeader(onPreviousMenu: (() -> Unit)? = null) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.standard_row_height)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            stringResource(R.string.select_app),
            style = MaterialTheme.typography.titleLarge
        )

        if (onPreviousMenu != null) {
            IconButton(
                onClick = onPreviousMenu,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.previous_menu)
                )
            }
        }
    }
}

open class OnPreviousMenuPreviewParameterProvider : PreviewParameterProvider<(() -> Unit)?> {
    override val values: Sequence<(() -> Unit)?> = sequenceOf(null, {})
}

@ThemedPreviews
@Composable
fun DrawerMenuHeaderPreview(@PreviewParameter(OnPreviousMenuPreviewParameterProvider::class) onPreviousMenu: (() -> Unit)?) {
    MyComposeTheme {
        Surface {
            DrawerMenuHeader(onPreviousMenu)
        }
    }
}

open class DrawerMenuPreviewParameterProvider : PreviewParameterProvider<@Composable () -> Unit> {
    val menuItems = SelectedApp.getMainMenuItems()

    override val values: Sequence<@Composable () -> Unit> = sequenceOf(
        { DrawerMenu(DrawerState(DrawerValue.Open), menuItems) },
        {
            val selectedApp = SelectedApp.ComponentResearchApp
            DrawerMenu(DrawerState(DrawerValue.Open), menuItems, selectedApp = selectedApp)
        }
    )
}

@ThemedPreviews
@Composable
fun DrawerMenuPreview(@PreviewParameter(DrawerMenuPreviewParameterProvider::class) content: @Composable () -> Unit) {
    MyComposeTheme(content = content)
}
