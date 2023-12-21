package com.example.mycompose

import android.util.Log
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import com.example.mycompose.ui.theme.MyComposeTheme
import org.junit.Rule
import org.junit.Test

class TipCalculatorActivityAndroidTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun calculateTip_15DefaultPercentTip() {
        val amount = 200.00
        val expectedTip = calculateTip(amount = amount)
        val expectedOutput = "Tip Amount: $expectedTip"

        Log.i("MY_COMPOSE", expectedOutput)

        composeTestRule.setContent {
            MyComposeTheme {
                TipTimeLayout()
            }
        }

        composeTestRule.onNodeWithText("Bill Amount")
            .performTextInput("$amount")

        composeTestRule.onNodeWithText(expectedOutput)
            .assertExists("No node with this text was found.")
    }

}