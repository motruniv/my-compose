package com.example.mycompose.component_research

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.mycompose.component_research.ui.ComponentResearchApp
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            ComponentResearchTheme {
                ComponentResearchApp()
            }
        }
    }
}

@Preview(
    name = "Light Mode",
    showBackground = true,
    showSystemUi = true,
    apiLevel = 34
)
@Preview(
    name = "Dark Mode",
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    apiLevel = 34
)
@Composable
fun MainActivityPreview() {
    ComponentResearchTheme {
        ComponentResearchApp()
    }
}
