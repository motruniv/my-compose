package com.example.mycompose.component_research.ui.home_screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme

@Composable
fun ButtonShowcase(onClick: () -> Unit = {}) {
    Column {
        FilledButtonShowcase(onClick)
        ColumnSpacer()
        TransparentButtonShowcase(onClick)
        ColumnSpacer()
        FloatingActionButtonShowcase(onClick)
        ColumnSpacer()
        SingleChoiceSegmentedButton()
    }
}

@Composable
fun FilledButtonShowcase(onClick: () -> Unit = {}) {
    Row {
        Button(onClick = onClick) {
            Text("Filled")
        }

        RowSpacer()

        FilledTonalButton(onClick = onClick) {
            Text("Tonal")
        }

        RowSpacer()

        ElevatedButton(onClick = onClick) {
            Text("Elevated")
        }
    }
}

@Composable
fun TransparentButtonShowcase(onClick: () -> Unit = {}) {
    Row {
        OutlinedButton(onClick = onClick) {
            Text("Outlined")
        }

        RowSpacer()

        TextButton(onClick = onClick) {
            Text("Text Button")
        }
    }
}

@Composable
fun FloatingActionButtonShowcase(onClick: () -> Unit = {}) {
    Row {
        SmallFloatingActionButton(
            onClick = onClick
        ) {
            Icon(Icons.Filled.Add, "Small floating action button.")
        }

        RowSpacer()

        FloatingActionButton(
            onClick = onClick
        ) {
            Icon(Icons.Filled.Add, "Floating action button.")
        }

        RowSpacer()

        LargeFloatingActionButton(
            onClick = onClick
        ) {
            Icon(Icons.Filled.Add, "Large floating action button.")
        }

        RowSpacer()

        ExtendedFloatingActionButton(
            onClick = onClick,
            icon = { Icon(Icons.Filled.Add, "Extended floating action button.") },
            text = { Text(text = "Extended") },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingleChoiceSegmentedButton(modifier: Modifier = Modifier) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val options = listOf("Day", "Month", "Week")

    SingleChoiceSegmentedButtonRow {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = options.size
                ),
                onClick = { selectedIndex = index },
                selected = index == selectedIndex,
                label = { Text(label) }
            )
        }
    }
}

@Preview(showBackground = true, apiLevel = 34)
@Composable
fun ButtonShowcasePreview() {
    ComponentResearchTheme {
        ButtonShowcase()
    }
}
