package com.example.mycompose.component_research.ui.home_screen.image_page

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mycompose.R
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme
import kotlinx.coroutines.CoroutineScope

@Composable
fun ImagePage(
    modifier: Modifier,
    contentPadding: PaddingValues,
    scope: CoroutineScope? = null,
    snackbarHostState: SnackbarHostState? = null
) {
    Column(
        modifier
            .padding(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            )
            .padding(horizontal = dimensionResource(R.dimen.padding_small))
            .verticalScroll(rememberScrollState())
    ) {
        ImageShowcase()
        ColumnSpacer()
        GraphicsShowcase()
        ColumnSpacer()
    }
}

@Preview(showBackground = true, apiLevel = 34)
@Composable
fun ImagePagePreview() {
    ComponentResearchTheme {
        ImagePage(
            Modifier,
            PaddingValues(8.dp)
        )
    }
}
