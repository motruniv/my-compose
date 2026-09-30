package com.example.mycompose.common.ui.utils

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.example.mycompose.ui.theme.AppDimensions

fun Modifier.standardPadding(
    contentPadding: PaddingValues,
    defaultValue: Dp = AppDimensions.paddingSmall
): Modifier = this.padding(
    top = contentPadding.calculateTopPadding(),
    bottom = contentPadding.calculateBottomPadding(),
    start = defaultValue,
    end = defaultValue
)
