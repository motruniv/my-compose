package com.example.mycompose.common.ui.utils

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

sealed class UiText {
    // For regular strings (e.g., from API)
    data class DynamicString(val value: String) : UiText()

    // For strings from resources (with argument support)
    class StringResource(
        @StringRes val resId: Int,
        vararg val args: Any
    ) : UiText()

    // Helper function for getting a string in Composable
    @Composable
    fun asString(): String {
        return when (this) {
            is DynamicString -> value
            is StringResource -> stringResource(resId, *args)
        }
    }

    // Helper function for getting a string outside of Composable (e.g., in Toast)
    fun asString(context: Context): String {
        return when (this) {
            is DynamicString -> value
            is StringResource -> context.getString(resId, *args)
        }
    }
}