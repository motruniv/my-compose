package com.example.mycompose.component_research.ui.home_screen

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RowSpacer(size: Dp = 8.dp) {
    Spacer(Modifier.width(size))
}

@Composable
fun ColumnSpacer(size: Dp = 8.dp) {
    Spacer(Modifier.height(size))
}
