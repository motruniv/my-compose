package com.example.mycompose.common.ui.menus

import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mycompose.common.ui.utils.LightPreview
import com.example.mycompose.common.ui.utils.UiText
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme

data class SimpleSpinnerUiState(
    val items: List<String>,
    val selectedItemText: String,
    val spinnerLabel: UiText? = null
)

class SimpleSpinnerUiEvents(
    val onItemSelected: (String) -> Unit = {},
)

@Composable
fun SimpleSpinner(
    modifier: Modifier = Modifier,
    uiState: SimpleSpinnerUiState,
    uiEvents: SimpleSpinnerUiEvents
) {
    SimpleSpinner(
        modifier = modifier,
        items = uiState.items,
        selectedItemText = uiState.selectedItemText,
        onItemSelected = uiEvents.onItemSelected,
        spinnerLabel = uiState.spinnerLabel?.asString()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleSpinner(
    modifier: Modifier = Modifier,
    items: List<String>,
    selectedItemText: String,
    onItemSelected: (String) -> Unit = {},
    spinnerLabel: String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    // Container for Spinner
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        // An input field that looks like a Spinner
        OutlinedTextField(
            modifier = modifier.menuAnchor(), // Important for menu anchoring
            readOnly = true,
            value = selectedItemText,
            onValueChange = {},
            label = { spinnerLabel?.let { Text(it) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
        )

        // The drop-down menu itself
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            items.forEach { itemText ->
                DropdownMenuItem(
                    text = { Text(itemText) },
                    onClick = {
                        onItemSelected(itemText)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@LightPreview
@Composable
fun SimpleSpinnerPreview() {
    ComponentResearchTheme {
        SimpleSpinner(
            items = listOf("Item 1", "Item 2", "Item 3"),
            selectedItemText = "Item 2"
        )
    }
}

@LightPreview
@Composable
fun SimpleSpinnerPreview2() {
    ComponentResearchTheme {
        val spinnerUiState = SimpleSpinnerUiState(
            listOf("Item 1", "Item 2", "Item 3"),
            "Item 3",
            UiText.DynamicString("Select item")
        )
        val spinnerUiEvents = SimpleSpinnerUiEvents()
        SimpleSpinner(Modifier.width(300.dp), spinnerUiState, spinnerUiEvents)
    }
}