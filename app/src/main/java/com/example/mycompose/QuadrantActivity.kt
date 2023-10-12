package com.example.mycompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.ui.Modifier
import com.example.mycompose.ui.theme.MyComposeTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview

class QuadrantActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyComposeTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colors.background
                ) {
                    Quadrant()
                }
            }
        }
    }

}

@Composable
fun Quadrant(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxSize()) {
        Column(modifier = modifier.weight(weight = 1F)) {
            InfoBox(
                modifier = Modifier.weight(weight = 1F),
                titleResId = R.string.text_composable,
                backgroundRgbColor = 0xFFEADDFF
            )

            InfoBox(
                modifier = Modifier.weight(weight = 1F),
                titleResId = R.string.row_composable,
                backgroundRgbColor = 0xFFB69DF8
            )
        }

        Column(modifier = modifier.weight(weight = 1F, fill = true)) {
            InfoBox(
                modifier = Modifier.weight(weight = 1F),
                titleResId = R.string.image_composable,
                backgroundRgbColor = 0xFFD0BCFF
            )

            InfoBox(
                modifier = Modifier.weight(weight = 1F),
                titleResId = R.string.column_composable,
                backgroundRgbColor = 0xFFF6EDFF
            )
        }
    }
}

@Composable
private fun InfoBox(modifier: Modifier, @StringRes titleResId: Int, backgroundRgbColor: Long) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(color = Color(backgroundRgbColor))
    ) {
        Text(text = stringResource(id = titleResId))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun QuadrantPreview() {
    MyComposeTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colors.background
        ) {
            Quadrant()
        }
    }
}