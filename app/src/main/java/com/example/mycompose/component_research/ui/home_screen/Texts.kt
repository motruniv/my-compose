package com.example.mycompose.component_research.ui.home_screen

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycompose.LOG_TAG
import com.example.mycompose.component_research.data.DataSource
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme

@Composable
fun TextShowcase() {
    SelectionContainer {
        Column {
            Text(
                text = "Title Large",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Body Large",
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "Body Large - Default",
            )

            Text(
                text = "Label Large",
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                text = "Text with shadow",
                style = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    shadow = Shadow(color = Color.Gray, offset = Offset(5.0f, 10.0f), blurRadius = 3f)
                )
            )

            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.Red)) {
                        append("Multi")
                    }

                    withStyle(SpanStyle(color = Color.Green)) {
                        append("-")
                    }

                    withStyle(SpanStyle(color = Color.Blue)) {
                        append("color")
                    }

                    append(" text")
                }
            )

            val linkUrl = "https://developer.android.com/jetpack/compose"
            val linkStyle = SpanStyle(
                textDecoration = TextDecoration.Underline,
                fontStyle = FontStyle.Italic,
                color = Color.Blue
            )

            HtmlText(
                "Build <b>better apps</b> faster with <a href=\"$linkUrl\">Jetpack Compose</a>",
                linkStyle
            )

            Text(
                buildAnnotatedString {
                    append("Alternative way to add a link ")

                    val linkAnnotationUrl = LinkAnnotation.Url(linkUrl, TextLinkStyles(linkStyle))
                    withLink(linkAnnotationUrl) { append("Jetpack Compose") }
                }
            )

            // Display a link in the text and log link URL whenever user clicks on it.
            // In that case we handle the link using openUri method of the LocalUriHandler.
            val uriHandler = LocalUriHandler.current

            Text(
                buildAnnotatedString {
                    append("Link with custom response ")

                    val linkAnnotationUrl = LinkAnnotation.Url(linkUrl, TextLinkStyles(linkStyle)) {
                        val url = (it as LinkAnnotation.Url).url
                        Log.i(LOG_TAG, "Link URL: $url")
                        uriHandler.openUri(url)
                    }

                    withLink(linkAnnotationUrl) { append("Jetpack Compose") }
                }
            )

            val gradientColors = DataSource.rainbowColors
            val gradientBrush = Brush.linearGradient(colors = gradientColors)
            val gradientText = "Gradient text for rainbow simulation \uD83D\uDE09"

            Text(
                text = gradientText,
                style = TextStyle(brush = gradientBrush)
            )

            Text(
                text = gradientText,
                style = TextStyle(brush = gradientBrush, alpha = 0.5f)
            )

            Text(text = "Hello, world! 👋😊\uD83D\uDE0A")

            DisableSelection {
                val marqueeText = "Very long text with marquee effect"

                Surface(
                    Modifier.width(200.dp),
                    color = Color.LightGray
                ) {
                    Text(
                        text = marqueeText,
                        modifier = Modifier.basicMarquee()
                    )
                }

                ColumnSpacer(4.dp)

                Text(
                    text = marqueeText,
                    modifier = Modifier
                        .width(200.dp)
                        .border(BorderStroke(1.dp, Color.Gray))
                        .basicMarquee()
                )

                ColumnSpacer(4.dp)

                Text(
                    text = "Very long text with ellipsis effect",
                    modifier = Modifier
                        .width(200.dp)
                        .border(BorderStroke(1.dp, Color.Gray)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HtmlText(
    htmlString: String,
    linkStyle: SpanStyle = SpanStyle(textDecoration = TextDecoration.Underline, color = Color.Blue)
) {
    Text(
        AnnotatedString.fromHtml(htmlString, TextLinkStyles(linkStyle))
    )
}

@Preview(showBackground = true, apiLevel = 34)
@Composable
fun TextShowcasePreview() {
    ComponentResearchTheme {
        TextShowcase()
    }
}
