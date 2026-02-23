package com.example.mycompose.component_research.ui.home_screen.edit_page

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import com.example.mycompose.R
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.component_research.ui.home_screen.image_page.CardHeader
import kotlinx.coroutines.CoroutineScope

@Composable
fun EditPage(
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
        TextFieldShowcase()
        ColumnSpacer(16.dp)
        MenuShowcase()
        ColumnSpacer()
        CardHeader("The end")
    }
}
