package com.example.mycompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import com.example.mycompose.common.ui.utils.ThemedPreviewsSystemUi
import com.example.mycompose.ui.MyComposeApp
import com.example.mycompose.ui.app_theme.MyComposeTheme

class AppMainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MyComposeTheme {
                MyComposeApp()
            }
        }
    }
}

@ThemedPreviewsSystemUi
@Composable
fun AppMainActivityPreview() {
    MyComposeTheme {
        MyComposeApp()
    }
}
