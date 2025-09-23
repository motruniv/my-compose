package com.example.mycompose.component_research.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.example.mycompose.R
import kotlinx.coroutines.delay

@Composable
fun DisplayComposableWithDelay(
    delayMillis: Long = 1000L,
    content: @Composable () -> Unit
) {
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(delayMillis)
        showContent = true
    }

    if (showContent) {
        content.invoke()
    } else {
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.padding_small))
                    .size(dimensionResource(R.dimen.circular_progress_indicator_size))
            )
        }
    }
}
