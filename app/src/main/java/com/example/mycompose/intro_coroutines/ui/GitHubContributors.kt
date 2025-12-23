package com.example.mycompose.intro_coroutines.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mycompose.R
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.home_screen.RowSpacer
import com.example.mycompose.ui.app_theme.MyComposeTheme

@Composable
fun GitHubContributors(modifier: Modifier = Modifier) {
    Column(
        modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.github_contributors),
            style = MaterialTheme.typography.titleLarge,
        )

        Row {
            Button(onClick = {}) {
                Text(stringResource(R.string.load_contributors))
            }

            RowSpacer()

            OutlinedButton(onClick = {}) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}

@ThemedPreviews
@Composable
fun GitHubContributorsPreview() {
    MyComposeTheme {
        GitHubContributors()
    }
}
