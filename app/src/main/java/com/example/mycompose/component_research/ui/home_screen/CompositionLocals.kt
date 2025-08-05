package com.example.mycompose.component_research.ui.home_screen

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun CompositionLocalShowcase() {
    // Surface provides contentColorFor(MaterialTheme.colorScheme.surface) by default.
    // This is to automatically make text and other content contrast to the background correctly.
    Surface {
        Column {
            Text("Uses Surface's provided content color")

            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.primary) {
                Text("Primary color provided by LocalContentColor")
                Text("This Text also uses primary as textColor")

                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.error) {
                    Text("This Text uses the error color now")
                }
            }
        }
    }
}