package com.example.mycompose.component_research.ui.common

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.example.mycompose.R

val googleFontProvider: GoogleFont.Provider by lazy {
    GoogleFont.Provider(
        providerAuthority = "com.google.android.gms.fonts",
        providerPackage = "com.google.android.gms",
        certificates = R.array.com_google_android_gms_fonts_certs
    )
}

fun getGoogleFontFamily(fontName: String) = FontFamily(
    Font(
        googleFont = GoogleFont(fontName),
        fontProvider = googleFontProvider,
        weight = FontWeight.Normal
    )
)
