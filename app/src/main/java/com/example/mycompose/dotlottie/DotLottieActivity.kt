package com.example.mycompose.dotlottie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mycompose.dotlottie.ui.DotLottieApp
import com.example.mycompose.ui.theme.MyComposeTheme

class DotLottieActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MyComposeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    DotLottieApp()
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DotLottieAppPreview() {
    MyComposeTheme {
        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            DotLottieApp()
        }
    }
}
