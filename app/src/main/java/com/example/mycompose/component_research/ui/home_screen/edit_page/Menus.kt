package com.example.mycompose.component_research.ui.home_screen.edit_page

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycompose.common.ui.menus.SimpleSpinner
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.component_research.ui.home_screen.image_page.CardHeader
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme

@Composable
fun MenuShowcase(
    spinnerViewModel: SimpleSpinnerViewModel = viewModel()
) {
    Column {
        CardHeader("Menus")
        ColumnSpacer()

        SimpleSpinner(
            Modifier,
            spinnerViewModel.items,
            spinnerViewModel.selectedItemText,
            { spinnerViewModel.updateSelectedItemText(it) },
            "Select option"
        )
    }
}

@ThemedPreviews
@Composable
fun MenuShowcasePreview() {
    ComponentResearchTheme {
        MenuShowcase()
    }
}