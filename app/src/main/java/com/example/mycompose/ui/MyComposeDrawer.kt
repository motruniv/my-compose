package com.example.mycompose.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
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
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.ui.app_theme.MyComposeTheme
import kotlinx.serialization.Serializable

interface NavMenuItem {

    @Composable
    fun getItemName() : String

    interface Submenu {
        fun getSubmenuItems(): List<NavMenuItem>
    }

    @Serializable
    open class NavMenuItemString(val value: String) : NavMenuItem {
        @Composable
        override fun getItemName() = value
    }

    @Serializable
    open class NavMenuItemResource(@StringRes val resId: Int) : NavMenuItem {
        @Composable
        override fun getItemName() = stringResource(resId)
    }
}

@Composable
fun DrawerMenu(
    drawerState: DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed),
    menuTitle: String? = null,
    menuItems: List<NavMenuItem> = listOf(),
    selectedMenuItem: NavMenuItem? = null,
    onDrawerItemClick: (NavMenuItem) -> Unit = {},
    content: @Composable () -> Unit = {}
) {

    val menuBackStack = rememberSaveable(
        saver = listSaver(
            save = { stateList -> stateList.toList() },  // Convert SnapshotStateList to a regular List for saving
            restore = { restoredList -> restoredList.toMutableStateList() } // Restore back to SnapshotStateList
        )
    ) { mutableStateListOf(menuItems) }

    @Composable
    fun DrawerMenuItem(menuItem: NavMenuItem) {
        NavigationDrawerItem(
            modifier = Modifier.fillMaxWidth(),
            label = { Text(menuItem.getItemName()) },
            badge = {
                if (menuItem is NavMenuItem.Submenu) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null)
                }
            },
            selected = menuItem == selectedMenuItem,
            onClick = {
                if (menuItem is NavMenuItem.Submenu) {
                    menuBackStack.add(menuItem.getSubmenuItems())
                } else {
                    onDrawerItemClick(menuItem)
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    val onPreviousMenu: (() -> Unit)? = if (menuBackStack.size > 1) {
                        { menuBackStack.removeAt(menuBackStack.lastIndex) }
                    } else null

                    DrawerMenuHeader(menuTitle, onPreviousMenu)

                    if (menuTitle != null) {
                        HorizontalDividerWithPadding()
                    } else {
                        ColumnSpacer()
                    }

                    menuBackStack.last().forEach { DrawerMenuItem(it) }
                }
            }
        },
        drawerState = drawerState,
        content = content
    )
}

@Composable
private fun DrawerMenuHeader(
    menuTitle: String? = null,
    onPreviousMenu: (() -> Unit)? = null
) {
    if (menuTitle != null || onPreviousMenu != null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.standard_row_height)),
            contentAlignment = Alignment.Center
        ) {
            if (menuTitle != null) {
                Text(
                    text = menuTitle,
                    style = MaterialTheme.typography.titleLarge
                )
            }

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
}

private const val previewMenuTitle = "Make a choice"

open class OnPreviousMenuPreviewParameterProvider : PreviewParameterProvider<(() -> Unit)?> {
    override val values: Sequence<(() -> Unit)?> = sequenceOf(null, {})
}

@ThemedPreviews
@Composable
fun DrawerMenuHeaderPreview(@PreviewParameter(OnPreviousMenuPreviewParameterProvider::class) onPreviousMenu: (() -> Unit)?) {
    MyComposeTheme {
        Surface {
            DrawerMenuHeader(previewMenuTitle, onPreviousMenu)
        }
    }
}

open class DrawerMenuPreviewParameterProvider : PreviewParameterProvider<@Composable () -> Unit> {
    val submenu1: NavMenuItem = object : NavMenuItem.NavMenuItemString("Submenu 1"), NavMenuItem.Submenu {
        override fun getSubmenuItems(): List<NavMenuItem> = listOf()
    }

    val menuItems: List<NavMenuItem> = listOf(
        submenu1,
        NavMenuItem.NavMenuItemString("Item 1"),
        NavMenuItem.NavMenuItemString("Item 2"),
        NavMenuItem.NavMenuItemString("Item 3")
    )

    override val values: Sequence<@Composable () -> Unit> = sequenceOf(
        { DrawerMenu(DrawerState(DrawerValue.Open), null, menuItems) },
        {
            val selectedMenuItem = menuItems[menuItems.lastIndex]
            DrawerMenu(DrawerState(DrawerValue.Open), previewMenuTitle, menuItems, selectedMenuItem)
        }
    )
}

@ThemedPreviews
@Composable
fun DrawerMenuPreview(@PreviewParameter(DrawerMenuPreviewParameterProvider::class) content: @Composable () -> Unit) {
    MyComposeTheme(content = content)
}
