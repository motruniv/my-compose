package com.example.mycompose.component_research.ui.home_screen

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.mycompose.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComponentResearchTopAppBar() {
    CenterAlignedTopAppBar(
        title = {
            Text(stringResource(R.string.component_research_app_name))
        }
    )
}
