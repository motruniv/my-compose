package com.example.mycompose.component_research.ui.common

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun HorizontalDividerWithPadding(verticalPadding: Dp = 8.dp) =
    HorizontalDivider(Modifier.padding(vertical = verticalPadding))