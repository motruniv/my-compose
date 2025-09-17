package com.example.mycompose.component_research.ui

import android.util.Log
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mycompose.LOG_TAG
import com.example.mycompose.component_research.ui.home_screen.ComponentResearchTopAppBar
import com.example.mycompose.component_research.ui.home_screen.HomeNavigationBar
import com.example.mycompose.component_research.ui.home_screen.NewPageStub
import com.example.mycompose.component_research.ui.home_screen.edit_page.EditPage
import com.example.mycompose.component_research.ui.home_screen.image_page.ImagePage
import com.example.mycompose.component_research.ui.home_screen.view_page.ViewPage
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme
import kotlinx.coroutines.launch

@Composable
fun ComponentResearchApp(modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val pagerState = rememberPagerState(pageCount = { 4 })

    Scaffold(
        topBar = { ComponentResearchTopAppBar() },
        bottomBar = {
            HomeNavigationBar { page ->
                scope.launch {
                    pagerState.scrollToPage(page)
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { contentPadding ->
        Log.i(LOG_TAG, "contentPadding: $contentPadding") // FIXME: delete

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
