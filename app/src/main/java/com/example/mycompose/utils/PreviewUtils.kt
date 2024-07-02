package com.example.mycompose.utils

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp

@Composable
fun previewStub() : Boolean {
    if (LocalInspectionMode.current) {
        Text(
            text = "Preview not available",
            modifier = Modifier.padding(8.dp)
        )

        return true
    } else {
        return false
    }
}