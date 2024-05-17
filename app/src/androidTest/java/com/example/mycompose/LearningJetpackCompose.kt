package com.example.mycompose

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LearningJetpackCompose {

    @Test
    fun testMutableState() {
        val intState: MutableState<Int> = mutableStateOf(1)
        Log.i(LOG_TAG, "intState.value: ${intState.value}")

        intState.value = 2
        Log.i(LOG_TAG, "intState.value: ${intState.value}")

        var intBy by intState
        Log.i(LOG_TAG, "intBy: $intBy")

        intBy = 3
        Log.i(LOG_TAG, "intState.value: ${intState.value}")
        Log.i(LOG_TAG, "intBy: $intBy")

        assertThat(intState.value).isEqualTo(3)
        assertThat(intBy).isEqualTo(3)
    }

}