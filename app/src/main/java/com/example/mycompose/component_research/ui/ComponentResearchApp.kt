package com.example.mycompose.component_research.ui

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mycompose.LOG_TAG
import com.example.mycompose.R
import com.example.mycompose.component_research.ui.home_screen.ButtonShowcase
import com.example.mycompose.component_research.ui.home_screen.CardWithPadding
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.component_research.ui.home_screen.ComponentResearchTopAppBar
import com.example.mycompose.component_research.ui.home_screen.CompositionLocalShowcase
import com.example.mycompose.component_research.ui.home_screen.FilledButtonShowcase
import com.example.mycompose.component_research.ui.home_screen.NavigationBarShowcase
import com.example.mycompose.component_research.ui.home_screen.OutlinedCardWithPadding
import com.example.mycompose.component_research.ui.home_screen.RichTooltipShowcase
import com.example.mycompose.component_research.ui.home_screen.RowSpacer
import com.example.mycompose.component_research.ui.home_screen.ShapeShowcase
import com.example.mycompose.component_research.ui.home_screen.SingleChoiceSegmentedButton
import com.example.mycompose.component_research.ui.home_screen.TextShowcase
import com.example.mycompose.component_research.ui.home_screen.TransparentButtonShowcase
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme
import kotlinx.coroutines.launch

@Composable
fun ComponentResearchApp(modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = { ComponentResearchTopAppBar() },
        bottomBar = { NavigationBarShowcase() },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { contentPadding ->
        Log.i(LOG_TAG, "contentPadding: $contentPadding") // FIXME: delete

        Column(
            modifier
                .padding(top = contentPadding.calculateTopPadding())
                .padding(horizontal = dimensionResource(R.dimen.padding_small))
                .verticalScroll(rememberScrollState())
        ) {
            Text("Buttons")
            ButtonShowcase()
            ColumnSpacer()

            CardWithPadding {
                Text("Standard card")
                CardContent(onActionButtonClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Snackbar")
                    }
                })
            }

            ColumnSpacer()

            CardWithPadding(containerColor = Color.Transparent) {
                Text("Transparent card")
                CardContent()
            }

            ColumnSpacer()

            CardWithPadding(containerColor = MaterialTheme.colorScheme.tertiaryContainer) {
                Text("Filled card")
                CardContent()
            }

            ColumnSpacer()

            OutlinedCardWithPadding() {
                Text("Outlined card")
                CardContent()
            }

            ColumnSpacer()

            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                shape = MaterialTheme.shapes.medium
            ) {
                CardWithPadding(containerColor = Color.Transparent) {
                    TextShowcase()
                }
            }

            ColumnSpacer()

            OutlinedCardWithPadding(containerColor = Color.Transparent) {
                CompositionLocalShowcase()
            }

            ColumnSpacer()

            OutlinedCardWithPadding(containerColor = Color.Transparent) {
                ShapeShowcase()
            }

            ColumnSpacer(contentPadding.calculateBottomPadding())
        }
    }
}

@Composable
fun CardContent(onActionButtonClick: () -> Unit = {}) {
    Column {
        FilledButtonShowcase()
        ColumnSpacer()
        TransparentButtonShowcase()
        ColumnSpacer()

        Row {
            RichTooltipShowcase(richTooltipText = "Click this button to show the Snackbar.") {
                SmallFloatingActionButton(onClick = onActionButtonClick) {
                    Icon(Icons.Filled.Star, null)
                }
            }

            RowSpacer()
            SingleChoiceSegmentedButton()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ComponentResearchAppPreview() {
    ComponentResearchTheme {
        ComponentResearchApp()
    }
}
