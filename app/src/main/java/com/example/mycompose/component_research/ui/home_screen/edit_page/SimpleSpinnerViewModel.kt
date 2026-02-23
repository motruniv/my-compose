package com.example.mycompose.component_research.ui.home_screen.edit_page

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mycompose.common.core.logt

class SimpleSpinnerViewModel : ViewModel() {

    val items = listOf("Option 1", "Option 2", "Option 3", "Option 4")

    var selectedItemText by mutableStateOf(items[0])
        private set

    fun updateSelectedItemText(value: String) {
        selectedItemText = value
        logt("selectedItemText = $selectedItemText")
    }
}