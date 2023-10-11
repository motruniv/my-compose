package com.example.mycompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
        Column(modifier = modifier.weight(weight = 1F, fill = true)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .fillMaxSize()
                    .weight(weight = 1F, fill = true)
                    .background(color = Color(0xFFEADDFF))
            ) {
                Text(text = stringResource(id = R.string.text_composable))
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .fillMaxSize()
                    .weight(weight = 1F, fill = true)
                    .background(color = Color(0xFFB69DF8))
            ) {
                Text(text = stringResource(id = R.string.row_composable))
            }
        }

        Column(modifier = modifier.weight(weight = 1F, fill = true)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .fillMaxSize()
                    .weight(weight = 1F, fill = true)
                    .background(color = Color(0xFFD0BCFF))
            ) {
                Text(text = stringResource(id = R.string.image_composable))
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .fillMaxSize()
                    .weight(weight = 1F, fill = true)
                    .background(color = Color(0xFFF6EDFF))
            ) {
                Text(text = stringResource(id = R.string.column_composable))
            }
        }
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