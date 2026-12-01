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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.mycompose.R
import com.example.mycompose.common.core.logt
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.common.HorizontalDividerWithPadding
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.ui.app_theme.MyComposeTheme
import com.example.mycompose.ui.model.NavMenuItem
import com.example.mycompose.ui.model.NavMenuItemImpl
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import kotlinx.serialization.serializer

@Composable
fun rememberMenuBackStack(
    initialMenu: List<NavMenuItem> = emptyList(),
    menuSavedStateConfig: SavedStateConfiguration = SavedStateConfiguration.DEFAULT
): SnapshotStateList<List<NavMenuItem>> {
    // Cache the serializer itself so as not to recreate it on each recomposition.
    val stackSerializer = remember {
        SnapshotStateListSerializer(ListSerializer(serializer<NavMenuItem>()))
    }

    val savedStack: SnapshotStateList<List<NavMenuItem>> = rememberSerializable(
        serializer = stackSerializer,
        configuration = menuSavedStateConfig
    ) {
        listOf(initialMenu).toMutableStateList()
    }

    return savedStack
}

@Composable
fun DrawerMenu(
    drawerState: DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed),
    menuTitle: String? = null,
    menuItems: List<NavMenuItem> = listOf(),
    menuSavedStateConfig: SavedStateConfiguration = SavedStateConfiguration.DEFAULT,
    selectedMenuItem: NavMenuItem? = null,
    onDrawerItemClick: (NavMenuItem) -> Unit = {},
    content: @Composable () -> Unit = {}
) {
    val menuBackStack = rememberMenuBackStack(menuItems, menuSavedStateConfig)
    logt("menuBackStack: size = ${menuBackStack.size}, last = ${menuBackStack.last()}")

    @Composable
    fun DrawerMenuItem(menuItem: NavMenuItem) {
        NavigationDrawerItem(
            modifier = Modifier.fillMaxWidth(),
            label = { Text(menuItem.getItemName()) },
            badge = {
                if (menuItem.getSubmenuItems() != null) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null)
                }
            },
            selected = menuItem == selectedMenuItem,
            onClick = {
                val submenuItems = menuItem.getSubmenuItems()

                if (submenuItems != null) {
                    menuBackStack.add(submenuItems)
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

class OnPreviousMenuPreviewParameterProvider : PreviewParameterProvider<(() -> Unit)?> {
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

@OptIn(ExperimentalSerializationApi::class)
private val menuSavedStateConfigForPreview = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavMenuItem::class) {
            subclass(NavMenuItemImpl::class)
        }
    }
}

class DrawerMenuPreviewParameterProvider : PreviewParameterProvider<@Composable () -> Unit> {

    val menuItems: List<NavMenuItem> = listOf(
        NavMenuItemImpl("Submenu 1", listOf()),
        NavMenuItemImpl("Item 1"),
        NavMenuItemImpl("Item 2"),
        NavMenuItemImpl("Submenu 2", listOf()),
        NavMenuItemImpl("Item 3")
    )

    override val values: Sequence<@Composable () -> Unit> = sequenceOf(
        {
            DrawerMenu(
                DrawerState(DrawerValue.Open),
                menuItems = menuItems,
                menuSavedStateConfig = menuSavedStateConfigForPreview
            )
        },
        {
            val selectedMenuItem = menuItems[menuItems.lastIndex]

            DrawerMenu(
                DrawerState(DrawerValue.Open),
                menuTitle = previewMenuTitle,
                menuItems = menuItems,
                menuSavedStateConfig = menuSavedStateConfigForPreview,
                selectedMenuItem = selectedMenuItem
            )
        }
    )
}

@ThemedPreviews
@Composable
fun DrawerMenuPreview(@PreviewParameter(DrawerMenuPreviewParameterProvider::class) content: @Composable () -> Unit) {
    MyComposeTheme(content = content)
}
