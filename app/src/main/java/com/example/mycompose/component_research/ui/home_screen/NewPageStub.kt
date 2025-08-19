package com.example.mycompose.component_research.ui.home_screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.example.mycompose.R

@Composable
fun NewPageStub(
    modifier: Modifier,
    contentPadding: PaddingValues,
    pageName: String
) {
    Column(
        modifier
            .padding(top = contentPadding.calculateTopPadding())
            .padding(horizontal = dimensionResource(R.dimen.padding_small))
            .verticalScroll(rememberScrollState())
    ) {
        Text(pageName)
    }
}
