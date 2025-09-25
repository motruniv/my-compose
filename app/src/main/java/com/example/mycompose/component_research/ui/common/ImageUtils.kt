package com.example.mycompose.component_research.ui.common

fun createColorMatrix(contrast: Float = 1f, brightness: Float = 0f): FloatArray {
    return floatArrayOf(
        contrast, 0f, 0f, 0f, brightness,
        0f, contrast, 0f, 0f, brightness,
        0f, 0f, contrast, 0f, brightness,
        0f, 0f, 0f, 1f, 0f
    )
}