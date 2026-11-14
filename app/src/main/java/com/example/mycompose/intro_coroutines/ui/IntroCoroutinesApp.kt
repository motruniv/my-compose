package com.example.mycompose.intro_coroutines.ui

import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.mycompose.LOG_TAG
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.common.ui.utils.standardPadding
import com.example.mycompose.ui.app_theme.MyComposeTheme

@Composable
fun IntroCoroutinesApp(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues.Zero,
) {
    Log.i(LOG_TAG, "IntroCoroutinesApp is running")

    Surface(
        modifier
            .fillMaxWidth()
            .standardPadding(contentPadding)
    ) {
        GitHubContributors(modifier)
    }
}

@ThemedPreviews
@Composable
fun IntroCoroutinesAppPreview() {
    MyComposeTheme {
        IntroCoroutinesApp()
    }
}
