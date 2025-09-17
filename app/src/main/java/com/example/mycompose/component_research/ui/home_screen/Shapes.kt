package com.example.mycompose.component_research.ui.home_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.mycompose.R
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShapeShowcase() {
    FlowRow(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
        AddButton(RectangleShape)
        RowSpacer()
        AddButton(MaterialTheme.shapes.extraSmall)
        RowSpacer()
        AddButton(MaterialTheme.shapes.small)
        RowSpacer()
        AddButton(MaterialTheme.shapes.medium)
        RowSpacer()
        AddButton(MaterialTheme.shapes.large)
        RowSpacer()
        AddButton(MaterialTheme.shapes.extraLarge)
        RowSpacer()
        AddButton(CircleShape)
        RowSpacer()
    }
}

@Composable
private fun AddButton(shape: Shape) {
    LargeFloatingActionButton(
        onClick = {},
        shape = shape
    ) {
        Icon(Icons.Filled.Add, null)
    }
}

@Preview(showBackground = true, apiLevel = 34)
@Composable
fun ShapeShowcasePreview() {
    ComponentResearchTheme {
        ShapeShowcase()
    }
}
