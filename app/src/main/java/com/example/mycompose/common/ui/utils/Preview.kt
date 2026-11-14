package com.example.mycompose.common.ui.utils

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

const val BACKGROUND_DARK = 0xFF101418
/**
 * The space character before "Light Mode" in the "name" parameter is necessary because we want
 * to always show the preview for Light Mode before the preview for Dark Mode.
 */

@Preview(name = " Light Mode", apiLevel = 34, showBackground = true)
annotation class LightPreview

@Preview(name = " Light Mode with SystemUi", apiLevel = 34, showBackground = true, showSystemUi = true)
annotation class LightPreviewSystemUi

@Preview(name = "Dark Mode", apiLevel = 34, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = BACKGROUND_DARK)
annotation class DarkPreview

@Preview(name = "Dark Mode with SystemUi", apiLevel = 34, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = BACKGROUND_DARK, showSystemUi = true)
annotation class DarkPreviewSystemUi

@LightPreview
@DarkPreview
annotation class ThemedPreviews

@LightPreviewSystemUi
@DarkPreviewSystemUi
annotation class ThemedPreviewsSystemUi
