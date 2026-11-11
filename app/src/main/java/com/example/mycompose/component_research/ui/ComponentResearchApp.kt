package com.example.mycompose.component_research.ui

import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mycompose.LOG_TAG
import com.example.mycompose.common.core.logt
import com.example.mycompose.common.ui.utils.getString
import com.example.mycompose.component_research.ui.home_screen.HomeNavigationBar
import com.example.mycompose.component_research.ui.home_screen.NewPageStub
import com.example.mycompose.component_research.ui.home_screen.edit_page.EditPage
import com.example.mycompose.component_research.ui.home_screen.image_page.ImagePage
import com.example.mycompose.component_research.ui.home_screen.view_page.ViewPage
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme
import kotlinx.coroutines.launch

@Composable
fun ComponentResearchApp(
    modifier: Modifier = Modifier,
    outerPadding: PaddingValues = PaddingValues.Zero
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val pagerState = rememberPagerState(pageCount = { 4 })

    logt("outerPadding: ${outerPadding.getString()}")

    val adjustedPadding = PaddingValues(
        top = outerPadding.calculateTopPadding(),
        bottom = 0.dp, // The correct bottom padding should be provided by the inner Scaffold via the bottomBar parameter
        start = outerPadding.calculateStartPadding(LocalLayoutDirection.current),
        end = outerPadding.calculateEndPadding(LocalLayoutDirection.current)
    )

    Scaffold(
        modifier = modifier.padding(adjustedPadding),
        bottomBar = {
            HomeNavigationBar(pagerState.currentPage) { page ->
                scope.launch {
                    pagerState.scrollToPage(page)
                }
            }
        },
        contentWindowInsets = WindowInsets(top = 0), // We rely on the fact that the correct top padding should be provided by the outer Scaffold via the topBar parameter
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { contentPadding ->
        logt("contentPadding: ${contentPadding.getString()}")

        HorizontalPager(state = pagerState) { page ->
            Log.i(LOG_TAG, "Page #$page")

            when (page) {
                1 -> EditPage(modifier, contentPadding)
                2 -> ImagePage(modifier, contentPadding)
                3 -> NewPageStub(modifier, contentPadding,"New page")
                else -> ViewPage(modifier, contentPadding, scope, snackbarHostState)
            }
        }
    }
}

@Preview(showBackground = true, apiLevel = 34)
@Composable
fun ComponentResearchAppPreview() {
    ComponentResearchTheme {
        ComponentResearchApp()
    }
}
