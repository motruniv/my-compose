package com.example.mycompose.common.ui.graphics.vector

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

val ImageVector.intrinsicSize: Size
    get() = intrinsicSize(1f)

fun ImageVector.intrinsicSize(density: Float): Size =
    Size(defaultWidth.value * density, defaultHeight.value * density)

fun ImageVector.intrinsicSize(density: Density): Size = intrinsicSize(density.density)

@Composable
fun ImageVector.toImageBitmap(
    density: Density,
    layoutDirection: LayoutDirection,
    size: Size = intrinsicSize(density),
    color: Color = Color.Unspecified
): ImageBitmap {
    val image = ImageBitmap(
        width = size.width.toInt(),
        height = size.height.toInt(),
        config = ImageBitmapConfig.Argb8888
    )

    val canvas = Canvas(image)
    val painter = androidx.compose.ui.graphics.vector.rememberVectorPainter(this)

    CanvasDrawScope().draw(
        density = density,
        layoutDirection = layoutDirection,
        canvas = canvas,
        size = size
    ) {
        with(painter) {
            draw(
                size = size,
                colorFilter = if (color != Color.Unspecified) androidx.compose.ui.graphics.ColorFilter.tint(color) else null
            )
        }
    }

    return image
}
