package com.example.mycompose.android_snippets._plus

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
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
    title: String? = null,
    content: @Composable () -> Unit
) {
    Scaffold(
        topBar = { CodeSnippetTopBar(title) }
    ) { contentPadding ->
        Surface(
            modifier
                .fillMaxSize()
                .standardPadding(contentPadding)
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeSnippetTopBar(titleText: String? = null) {
    CenterAlignedTopAppBar(
        title = { titleText?.let { Text(it) } }
    )
}

@ThemedPreviews
@Composable
fun CodeSnippetScreenPreview() {
    MyComposeTheme {
        CodeSnippetScreen(title = "Snippet title") {
            Text("Snippet content")
        }
    }
}
