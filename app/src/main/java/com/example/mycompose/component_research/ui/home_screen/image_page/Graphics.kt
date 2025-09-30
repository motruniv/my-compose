package com.example.mycompose.component_research.ui.home_screen.image_page

import android.annotation.SuppressLint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.OvalShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawTransform
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.mycompose.R
import com.example.mycompose.common.ui.graphics.vector.toImageBitmap
import com.example.mycompose.component_research.ui.home_screen.OutlinedCardWithPadding
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme
import kotlin.math.floor

@Composable
fun GraphicsShowcase() {
    Column {
        OutlinedCardWithPadding(containerColor = Color.Transparent) {
            CardHeader("Graphics basics")
            GraphicsBasics()
        }
    }
}

@Composable
fun GraphicsBasics() {
    FlowRow(modifier = Modifier.fillMaxWidth()) {
        TransformRect {} // Displays initial shape without any transformations
        DrawPointerToInitialShape()

        TransformRect("rotate") {
            rotate(degrees = 45f)
        }

        TransformRect("translate; rotate") {
            translate(left = size.width / 4)
            rotate(degrees = 45f)
        }

        // The withTransform() function is not used
        val textMeasurer = rememberTextMeasurer()
        CustomCanvas(widthFraction = 0.33f) {
            drawFrameAndGrid()

            translate(left = size.width / 4) {
                rotate(degrees = 45f) {
                    drawMagentaRect()
                }
            }

            drawTransformDescription("translate {rotate {}}", textMeasurer)
        }

        TransformRect("translate") {
            translate(left = size.width / 4)
        }

        TransformRect("rotate; translate") {
            rotate(degrees = 45f)
            translate(left = size.width / 4)
        }

        // The withTransform() function is not used
        CustomCanvas(widthFraction = 0.33f) {
            drawFrameAndGrid()

            rotate(degrees = 45f) {
                translate(left = size.width / 4) {
                    drawMagentaRect()
                }
            }

            drawTransformDescription("rotate {translate {}}", textMeasurer)
        }

        TransformRect("rotate; scale; translate") {
            rotate(degrees = 45f)
            scale(1.0f, 0.5f)
            translate(left = size.width / 4, top = size.height / 4)
        }

        CustomCanvas(
            widthFraction = 0.33f,
            modifier = Modifier
                .drawWithCache {
                    // To get the performance benefit, we must construct the complex Path inside
                    // the outer drawWithCache block and use it inside the onDrawBehind or
                    // onDrawWithContent block.
                    val path = createTrianglePath()

                    onDrawWithContent {
                        drawContent()
                        drawPath(path, Color.Magenta, style = Stroke(width = 10f))
                    }
                }
        ) {
            drawFrameAndGrid()
        }

        val drawable = ShapeDrawable(OvalShape())
        drawable.colorFilter = PorterDuffColorFilter(Color.Magenta.toArgb(), PorterDuff.Mode.SRC_IN)
        CustomCanvas(widthFraction = 0.33f) {
            drawFrameAndGrid()

            drawIntoCanvas { canvas ->
                drawable.setBounds(0, 0, size.width.toInt(), size.height.toInt())
                drawable.draw(canvas.nativeCanvas)
            }
        }

        val dogImage = ImageBitmap.imageResource(id = R.drawable.koda)
        DrawScaledImage(dogImage)

        DrawScaledImage(ImageBitmap.imageResource(id = R.drawable.nox))
    }
}

@Composable
private fun DrawScaledImage(image: ImageBitmap) {
    val imageWidth = image.width
    val imageHeight = image.height

    CustomCanvas(widthFraction = 0.33f) {
        drawFrame()

        val dstSize = if (imageWidth > imageHeight) {
            IntSize(size.width.toInt(), size.width.toInt() * imageHeight / imageWidth)
        } else {
            IntSize(size.height.toInt() * imageWidth / imageHeight, size.height.toInt())
        }

        val dstOffset = IntOffset(
            floor((size.width - dstSize.width) / 2).toInt(),
            floor((size.height - dstSize.height) / 2).toInt()
        )

        drawImage(image, dstSize = dstSize, dstOffset = dstOffset)
    }
}

@Composable
private fun TransformRect(
    transformDescription: String? = null,
    transformBlock: DrawTransform.() -> Unit
) {
    val textMeasurer = rememberTextMeasurer()

    CustomCanvas(
        widthFraction = 0.33f,
        modifier = Modifier
            .drawWithCache {
                onDrawWithContent {
                    drawContent()
                    drawTransformDescription(transformDescription, textMeasurer)
                }
            })
    {
        drawFrameAndGrid()

        withTransform(transformBlock) {
            drawMagentaRect()
        }
    }
}

private fun DrawScope.drawFrameAndGrid(
    lineColor: Color = Color.LightGray,
    lineWidth: Float = 1.dp.toPx()
) {
    drawFrame(lineColor, lineWidth)

    drawLine(
        color = lineColor,
        start = Offset(0f, size.height / 2),
        end = Offset(size.width, size.height / 2),
        strokeWidth = lineWidth
    )

    drawLine(
        color = lineColor,
        start = Offset(size.width / 2, 0f),
        end = Offset(size.width / 2, size.height),
        strokeWidth = lineWidth
    )
}

private fun DrawScope.drawFrame(
    lineColor: Color = Color.LightGray,
    lineWidth: Float = 1.dp.toPx()
) {
    drawRect(
        color = lineColor,
        style = Stroke(width = lineWidth)
    )
}

private fun DrawScope.drawMagentaRect() {
    drawRect(
        color = Color.Magenta,
        size = size / 2f
    )
}

private fun DrawScope.drawTransformDescription(
    description: String?,
    textMeasurer: TextMeasurer
) {
    if (description != null) {
        val measuredText =
            textMeasurer.measure(
                AnnotatedString(description),
                constraints = Constraints.fitPrioritizingWidth(0, size.width.toInt(), 0, size.height.toInt()),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

        val offset = Offset(
            (size.width - measuredText.size.width) / 2,
            size.height - measuredText.size.height
        )

        drawText(measuredText, topLeft = offset, color = Color.Blue)
    }
}

private fun CacheDrawScope.createTrianglePath(): Path {
    val path = Path()
    path.moveTo(0f, 0f)
    path.lineTo(size.width / 2f, size.height / 2f)
    path.lineTo(size.width, 0f)
    path.close()

    return path
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
private fun CustomCanvas(
    modifier: Modifier = Modifier,
    widthFraction: Float = 0.5f,
    heightToWidth: Float = 1f,
    onDraw: DrawScope.() -> Unit,
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val imageHeight = screenWidth * widthFraction * heightToWidth

    Canvas(
        modifier = Modifier
            .fillMaxWidth(fraction = widthFraction)
            .height(imageHeight)
            .padding(dimensionResource(R.dimen.padding_small_x))
            .then(modifier),
        onDraw = onDraw
    )
}

@Composable
private fun DrawPointerToInitialShape() {
    val textMeasurer = rememberTextMeasurer()

    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val imageVector = Icons.Default.ArrowBack

    val imageBitmap = imageVector.toImageBitmap(
        density = density,
        layoutDirection = layoutDirection
    )

    CustomCanvas(widthFraction = 0.66f, heightToWidth = 0.5f) {
        translate(top = size.height / 4) {
            drawImage(
                imageBitmap,
                dstSize = IntSize(100, 50),
                colorFilter = ColorFilter.tint(Color.Blue)
            )

            drawText(
                textMeasurer,
                "Initial shape",
                topLeft = Offset(110f, 0f),
                style = TextStyle(color = Color.Blue)
            )
        }
    }
}

@Preview(showBackground = true, apiLevel = 34)
@Composable
fun GraphicsShowcasePreview() {
    ComponentResearchTheme {
        GraphicsShowcase()
    }
}
