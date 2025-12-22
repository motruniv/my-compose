package com.example.mycompose.intro_coroutines.ui

import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.example.mycompose.LOG_TAG
import com.example.mycompose.R
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.ui.app_theme.MyComposeTheme

@Composable
fun IntroCoroutinesApp(modifier: Modifier = Modifier) {
    Log.i(LOG_TAG, "IntroCoroutinesApp is running")

    Scaffold(
        topBar = { IntroCoroutinesAppTopBar() }
    ) { contentPadding ->
        Surface(
            modifier
                .fillMaxWidth()
                .padding(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding()
                )
                .padding(horizontal = dimensionResource(R.dimen.padding_small))
        ) {
            GitHubContributors(modifier)
        }
    }
}

@ThemedPreviews
@Composable
fun IntroCoroutinesAppPreview() {
    MyComposeTheme {
        IntroCoroutinesApp()
    }
}
