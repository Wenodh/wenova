package com.wenodh.wenova

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FocusDelayCountdownDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun cancelStopsPendingLaunch() {
        var cancelled = false
        var openedNow = false
        composeRule.setContent {
            MaterialTheme {
                FocusDelayCountdownDialog(
                    appLabel = "Example Game",
                    remainingSeconds = 4,
                    allowImmediateBypass = true,
                    onCancel = { cancelled = true },
                    onOpenNow = { openedNow = true }
                )
            }
        }

        composeRule.onNodeWithText("Before opening Example Game").assertIsDisplayed()
        composeRule.onNodeWithText("4").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("4 seconds remaining").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()

        composeRule.runOnIdle {
            assertEquals(true, cancelled)
            assertEquals(false, openedNow)
        }
    }

    @Test
    fun immediateBypassInvokesOpenNow() {
        var cancelled = false
        var openedNow = false
        composeRule.setContent {
            MaterialTheme {
                FocusDelayCountdownDialog(
                    appLabel = "Example Social",
                    remainingSeconds = 5,
                    allowImmediateBypass = true,
                    onCancel = { cancelled = true },
                    onOpenNow = { openedNow = true }
                )
            }
        }

        composeRule.onNodeWithText("Open now").assertIsDisplayed().performClick()
        composeRule.runOnIdle {
            assertEquals(true, openedNow)
            assertEquals(false, cancelled)
        }
    }

    @Test
    fun bypassActionIsHiddenWhenDisabled() {
        composeRule.setContent {
            MaterialTheme {
                FocusDelayCountdownDialog(
                    appLabel = "Example Game",
                    remainingSeconds = 3,
                    allowImmediateBypass = false,
                    onCancel = {},
                    onOpenNow = {}
                )
            }
        }

        composeRule.onNodeWithText("Cancel").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Open now").fetchSemanticsNodes().size)
    }

    @Test
    fun retroUsesCompactPixelStyleCopyAndUppercaseAppName() {
        composeRule.setContent {
            MaterialTheme {
                FocusDelayCountdownDialog(
                    appLabel = "Example Game",
                    remainingSeconds = 2,
                    allowImmediateBypass = true,
                    retroMode = true,
                    onCancel = {},
                    onOpenNow = {}
                )
            }
        }

        composeRule.onNodeWithText("FOCUS PAUSE").assertIsDisplayed()
        composeRule.onNodeWithText("EXAMPLE GAME").assertIsDisplayed()
        composeRule.onNodeWithText("WAIT BEFORE OPENING").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("2 seconds remaining").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Before opening Example Game").fetchSemanticsNodes().size)
    }
}
