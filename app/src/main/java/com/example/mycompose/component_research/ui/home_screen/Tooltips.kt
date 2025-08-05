package com.example.mycompose.component_research.ui.home_screen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RichTooltipShowcase(
    modifier: Modifier = Modifier,
    richTooltipTitle: String = "Rich Tooltip",
    richTooltipText: String = "Rich tooltips support multiple lines of informational text.",
    content: @Composable () -> Unit
) {
    TooltipBox(
        modifier = modifier,
        positionProvider = TooltipDefaults.rememberRichTooltipPositionProvider(),
        tooltip = {
            RichTooltip(title = { Text(richTooltipTitle) }) {
                Text(richTooltipText)
            }
        },
        state = rememberTooltipState(isPersistent = true)
    ) {
        content()
    }
}