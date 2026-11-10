package com.example.mycompose.android_snippets._plus

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.common.ui.utils.standardPadding
import com.example.mycompose.ui.app_theme.MyComposeTheme

@Composable
fun CodeSnippetScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues.Zero,
    content: @Composable () -> Unit
) {
    Surface(
        modifier
            .fillMaxSize()
            .standardPadding(contentPadding)
    ) {
        content()
    }
}

@ThemedPreviews
@Composable
fun CodeSnippetScreenPreview() {
    MyComposeTheme {
        CodeSnippetScreen {
            Text("Snippet content")
        }
    }
}
