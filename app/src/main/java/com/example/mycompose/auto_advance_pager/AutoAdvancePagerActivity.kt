package com.example.mycompose.auto_advance_pager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mycompose.auto_advance_pager.ui.AutoAdvancePagerApp
import com.example.mycompose.ui.theme.MyComposeTheme

class AutoAdvancePagerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MyComposeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AutoAdvancePagerApp()
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AutoAdvancePagerAppPreview() {
    MyComposeTheme {
        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            AutoAdvancePagerApp()
        }
    }
}
