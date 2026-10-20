package com.example.mycompose.common.ui.texts

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration

@Composable
fun HtmlText(
    htmlString: String,
    linkStyle: SpanStyle = SpanStyle(textDecoration = TextDecoration.Underline, color = Color.Blue),
    textAlign: TextAlign? = null
) {
    Text(
        AnnotatedString.fromHtml(htmlString, TextLinkStyles(linkStyle)),
        textAlign = textAlign
    )
}