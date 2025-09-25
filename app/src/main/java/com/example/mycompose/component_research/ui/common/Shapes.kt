package com.example.mycompose.component_research.ui.common

import androidx.annotation.FloatRange
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

class SquashedOval(
    @FloatRange(from = 0.0, to = 1.0) val widthFraction: Float = 1f,
    @FloatRange(from = 0.0, to = 1.0) val heightFraction: Float = 1f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val horizontalIndent = size.width * (1 - widthFraction) / 2
        val verticalIndent = size.height * (1 - heightFraction) / 2

        val path = Path().apply {
            addOval(
                Rect(
                    left = horizontalIndent,
                    top = verticalIndent,
                    right = size.width - horizontalIndent,
                    bottom = size.height - verticalIndent
                )
            )
        }

        return Outline.Generic(path = path)
    }
}