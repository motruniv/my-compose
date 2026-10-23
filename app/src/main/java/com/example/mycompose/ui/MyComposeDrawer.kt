package com.example.mycompose.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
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

@Composable
fun DrawerMenu(
    drawerState: DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed),
    selectedApp: SelectedApp = SelectedApp.NotSelected,
    onDrawerItemClick: (SelectedApp) -> Unit = {},
    content: @Composable () -> Unit = {}
) {

    @Composable
    fun DrawerMenuItem(selectedAppValue: SelectedApp) {
        NavigationDrawerItem(
            label = { Text(stringResource(selectedAppValue.appNameRes)) },
            selected = selectedApp == selectedAppValue,
            onClick = { onDrawerItemClick(selectedAppValue) },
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
        drawerState = drawerState,
        content = content
    )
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
        { DrawerMenu(rememberDrawerState(DrawerValue.Open)) },
        {
            val selectedApp = SelectedApp.ComponentResearchApp
            DrawerMenu(rememberDrawerState(DrawerValue.Open), selectedApp)
        }
    )
}

@ThemedPreviews
@Composable
fun DrawerMenuPreview(@PreviewParameter(DrawerMenuPreviewParameterProvider::class) content: @Composable () -> Unit) {
    MyComposeTheme(content = content)
}
