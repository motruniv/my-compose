package com.example.mycompose.component_research.ui.home_screen.view_page

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.googlefonts.isAvailableOnDevice
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import com.example.mycompose.LOG_TAG
import com.example.mycompose.component_research.ui.common.HorizontalDividerWithPadding
import com.example.mycompose.component_research.ui.common.TextSp
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme
import com.example.mycompose.component_research.ui.common.getGoogleFontFamily
import com.example.mycompose.component_research.ui.common.googleFontProvider
import kotlinx.coroutines.CoroutineExceptionHandler

@Composable
fun DownloadableFontShowcase() {
    Column {
        FontFamilyUsage()
        HorizontalDividerWithPadding()
        CustomExceptionHandler()
        HorizontalDividerWithPadding()
        DownloadableFonts()
    }
}

@Composable
private fun FontFamilyUsage() {
    val helloText = "Hello World!"
    val fontFamily = getGoogleFontFamily("Lobster Two")

    Column {
        Text(
            text = helloText,
            style = TextStyle(
                fontFamily = fontFamily,
            )
        )

        Text(
            text = helloText,
            fontFamily = fontFamily,
        )

        Text(
            text = helloText,
            fontFamily = fontFamily,
            fontSize = TextSp(16f)
        )

        Text(
            text = helloText,
            fontFamily = fontFamily,
            fontSize = TextSp(20f)
        )

        Text(
            text = helloText,
            fontFamily = fontFamily,
            fontStyle = FontStyle.Italic
        )
    }
}

@Composable
private fun DownloadableFonts() {
    val helloText = "Hello World!"
    val helloFontSize = TextSp(18f)

    // The font will not load if it is not present in the file https://fonts.gstatic.com/s/a/directory.xml.
    val fontList = listOf(
        "Asimovian",
        "Story Script",
        "Lato",
        "Lobster Two",
        "Open Sans",
        "Roboto",
        "Roboto Mono",
        "Kode Mono",
        "Dancing Script",
        "Pacifico",
        "Caveat",
        "Permanent Marker",
        "Indie Flower"
    )

    Column {
        fontList.forEach { fontName ->
            DisplayFont(helloText, fontName, helloFontSize)
        }
    }
}

@Composable
private fun DisplayFont(
    helloText: String,
    helloFontName: String,
    helloFontSize: TextUnit
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = helloText,
            fontFamily = getGoogleFontFamily(helloFontName),
            fontSize = helloFontSize
        )

        Text(
            text = helloFontName
        )
    }
}

@Composable
fun CustomExceptionHandler() {
    val context = LocalContext.current
    val handler = CoroutineExceptionHandler { _, throwable ->
//        Log.e(LOG_TAG, "There has been an issue:", throwable)
        Log.e(LOG_TAG, "There has been an issue: $throwable.message")
    }

    val availableOnDevice = googleFontProvider.isAvailableOnDevice(context)
    Log.i(LOG_TAG, "googleFontProvider.isAvailableOnDevice(): $availableOnDevice")

    CompositionLocalProvider(
        LocalFontFamilyResolver provides createFontFamilyResolver(context, handler)
    ) {
        val helloText = "Hello World!"

        Column {
            Text(text = helloText, fontFamily = getGoogleFontFamily("Roboto"))
            Text(text = helloText, fontFamily = getGoogleFontFamily("Asimovian"))
            Text(text = helloText, fontFamily = getGoogleFontFamily("Non-existent font"))
        }
    }
}

@Preview(showBackground = true, apiLevel = 34)
@Composable
fun ShapeShowcasePreview() {
    ComponentResearchTheme {
        DownloadableFontShowcase()
    }
}
