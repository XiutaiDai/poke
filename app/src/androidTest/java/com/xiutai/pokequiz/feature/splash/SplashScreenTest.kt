package com.xiutai.pokequiz.feature.splash

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.xiutai.pokequiz.R
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SplashScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun splashScreen_rendersTextsAndInvokesContinue() {
        var clicked = false

        composeRule.setContent {
            SplashScreenRoute(
                title = "Welcome",
                subtitle = "Get started",
                onContinue = { clicked = true }
            )
        }

        composeRule.onNodeWithText("Welcome").assertIsDisplayed()
        composeRule.onNodeWithText("Get started").assertIsDisplayed()

        val continueText = InstrumentationRegistry.getInstrumentation()
            .targetContext
            .getString(R.string.splash_start_button)

        composeRule.onNodeWithText(continueText).performClick()

        assertTrue(clicked)
    }
}