package com.example.mycompose.component_research.ui.home_screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme

@Composable
fun CardWithPadding(
    paddingValues: PaddingValues = PaddingValues(8.dp),
    containerColor: Color = Color.Unspecified,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(paddingValues)) {
            content()
        }
    }
}

@Composable
fun OutlinedCardWithPadding(
    paddingValues: PaddingValues = PaddingValues(8.dp),
    containerColor: Color = Color.Unspecified,
    borderColor: Color = Color.Gray,
    content: @Composable ColumnScope.() -> Unit
) {
    OutlinedCard(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(paddingValues)) {
            content()
        }
    }
}

@Preview(apiLevel = 34)
@Composable
fun CardWithPaddingPreview() {
    ComponentResearchTheme {
        CardWithPadding(containerColor = Color.Cyan) {
            Text("Filled card")
        }
    }
}

@Preview(apiLevel = 34)
@Composable
fun OutlinedCardWithPaddingPreview() {
    ComponentResearchTheme {
        OutlinedCardWithPadding(
            containerColor = Color.Cyan,
            borderColor = Color.Yellow
        ) {
            Text("Outlined Filled card")
        }
    }
}
