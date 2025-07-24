package com.example.mycompose._drafts.preview

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.mycompose.ui.theme.MyComposeTheme

@Composable
fun ExtendedFabExample(onClick: () -> Unit = {}) {
    ExtendedFloatingActionButton(
        onClick = { onClick() },
        icon = { Icon(Icons.Filled.Edit, "Extended floating action button.") },
        text = { Text(text = "Extended FAB") },
    )
}

@Composable
fun TextFabExample(onClick: () -> Unit = {}) {
    ExtendedFloatingActionButton(
        onClick = { onClick() },
        icon = {},
        text = { Text(text = "Text FAB") }
    )
}

@Preview
@Composable
fun ExtendedFabExamplePreview() {
    MyComposeTheme {
        Surface {
            ExtendedFabExample()
        }
    }
}

@Preview
@Composable
fun TextFabExamplePreview() {
    MyComposeTheme {
        Surface {
            TextFabExample()
        }
    }
}
